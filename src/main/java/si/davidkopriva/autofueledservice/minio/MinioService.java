package si.davidkopriva.autofueledservice.minio;

import static si.davidkopriva.autofueledservice.helper.Converters.convertInputStreamToBase64;
import static si.davidkopriva.autofueledservice.helper.MimeDetector.detectMime;

import io.minio.BucketExistsArgs;
import io.minio.GetBucketLifecycleArgs;
import io.minio.GetObjectArgs;
import io.minio.GetObjectTagsArgs;
import io.minio.ListObjectsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.Result;
import io.minio.SetBucketLifecycleArgs;
import io.minio.SetObjectTagsArgs;
import io.minio.errors.MinioException;
import io.minio.messages.Filter;
import io.minio.messages.Item;
import io.minio.messages.LifecycleConfiguration;
import io.minio.messages.Status;
import io.minio.messages.Tags;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.StreamSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import si.davidkopriva.autofueledservice.minio.entity.MinioItemNameDto;

@Service
public class MinioService {

  private static final Logger log = LoggerFactory.getLogger(MinioService.class);

  public static final String IMAGE_FILE_NAME = "image";
  public static final String RECEIPTS_PREFIX = "receipts/";
  private static final String RECEIPTS_LIFECYCLE_RULE_ID = "expire-receipts-7d";
  private static final int RECEIPT_RETENTION_DAYS = 7;

  private volatile boolean receiptLifecycleConfigured = false;

  @Value("${minio.username}")
  private String username;

  @Value("${minio.password}")
  private String password;

  @Value("${minio.bucket}")
  private String bucket;

  private MinioClient createMinioClient() {
    return MinioClient.builder()
        .endpoint("http://minio", 9000, false)
        .credentials(username, password)
        .build();
  }

  public ResponseEntity<Object> uploadFile(MultipartFile file, String fileName, String directory) {
    try {
      return uploadFile(
          file.getInputStream(),
          file.getSize(),
          file.getContentType(),
          fileName,
          directory,
          Map.of());
    } catch (IOException e) {
      return ResponseEntity.internalServerError().build();
    }
  }

  public ResponseEntity<Object> uploadFile(
      InputStream inputStream,
      long sizeInBytes,
      String contentType,
      String fileName,
      String directory,
      Map<String, String> tags) {

    try (MinioClient minioClient = createMinioClient()) {
      createBucketIfNotExists(minioClient);
      saveFile(
          minioClient, directory + "/" + fileName, inputStream, sizeInBytes, contentType, tags);
      return ResponseEntity.ok().build();
    } catch (Exception e) {
      return ResponseEntity.internalServerError().build();
    }
  }

  public String uploadTemporaryReceipt(byte[] bytes, String contentType, String extension)
      throws Exception {
    String normalizedExt = (extension == null || extension.isBlank()) ? ".jpg" : extension.trim();
    if (!normalizedExt.startsWith(".")) {
      normalizedExt = "." + normalizedExt;
    }
    String objectKey = RECEIPTS_PREFIX + UUID.randomUUID() + normalizedExt;

    try (MinioClient minioClient = createMinioClient()) {
      createBucketIfNotExists(minioClient);
      ensureReceiptsLifecycleRule(minioClient);
      saveFile(
          minioClient,
          objectKey,
          new ByteArrayInputStream(bytes),
          bytes.length,
          contentType,
          Map.of());
    }
    return objectKey;
  }

  private void ensureReceiptsLifecycleRule(MinioClient minioClient) {
    if (receiptLifecycleConfigured) {
      return;
    }
    try {
      List<LifecycleConfiguration.Rule> rules = new ArrayList<>();
      try {
        LifecycleConfiguration existing =
            minioClient.getBucketLifecycle(GetBucketLifecycleArgs.builder().bucket(bucket).build());
        if (existing != null && existing.rules() != null) {
          for (LifecycleConfiguration.Rule rule : existing.rules()) {
            if (RECEIPTS_LIFECYCLE_RULE_ID.equals(rule.id())) {
              if (rule.status() == Status.ENABLED
                  && rule.expiration() != null
                  && Integer.valueOf(RECEIPT_RETENTION_DAYS).equals(rule.expiration().days())) {
                receiptLifecycleConfigured = true;
                return;
              }
            } else {
              rules.add(rule);
            }
          }
        }
      } catch (Exception ignored) {
        // Bucket may not have a lifecycle configuration yet.
      }

      LifecycleConfiguration.Rule receiptRule =
          new LifecycleConfiguration.Rule(
              Status.ENABLED,
              null,
              new LifecycleConfiguration.Expiration(
                  (ZonedDateTime) null, RECEIPT_RETENTION_DAYS, null, null),
              new Filter(RECEIPTS_PREFIX),
              RECEIPTS_LIFECYCLE_RULE_ID,
              null,
              null,
              null);
      rules.add(receiptRule);

      minioClient.setBucketLifecycle(
          SetBucketLifecycleArgs.builder()
              .bucket(bucket)
              .config(new LifecycleConfiguration(rules))
              .build());
      receiptLifecycleConfigured = true;
    } catch (Exception e) {
      log.warn("Failed to configure 7-day lifecycle rule for '{}': {}", RECEIPTS_PREFIX, e.getMessage());
    }
  }

  public InputStream downloadFile(String fileName) {
    try (MinioClient minioClient = createMinioClient()) {
      return minioClient.getObject(GetObjectArgs.builder().bucket(bucket).object(fileName).build());
    } catch (Exception e) {
      return null;
    }
  }

  public ResponseEntity<Object> deleteFile(String fileName) {
    try (MinioClient minioClient = createMinioClient()) {
      minioClient.removeObject(RemoveObjectArgs.builder().bucket(bucket).object(fileName).build());
      return ResponseEntity.accepted().build();
    } catch (Exception e) {
      return ResponseEntity.internalServerError().build();
    }
  }

  public List<MinioItemNameDto> getDirFiles(String directory) {
    try (MinioClient minioClient = createMinioClient()) {
      if (checkIfBucketExists(minioClient)) {
        Iterable<Result<Item>> iterable =
            minioClient.listObjects(
                ListObjectsArgs.builder().bucket(bucket).prefix(directory).recursive(true).build());
        return StreamSupport.stream(iterable.spliterator(), true)
            .map(
                itemResult -> {
                  try {
                    Tags itemTags =
                        minioClient.getObjectTags(
                            GetObjectTagsArgs.builder()
                                .bucket(bucket)
                                .object(itemResult.get().objectName())
                                .build());
                    return new MinioItemNameDto(itemResult.get(), bucket, itemTags);
                  } catch (Exception e) {
                    throw new RuntimeException(e);
                  }
                })
            .toList();
      }
      return List.of();
    } catch (Exception e) {
      return List.of();
    }
  }

  private Optional<String> getVehicleImageName(List<MinioItemNameDto> allImages, Long vehicleId) {
    return allImages.stream()
        .map(MinioItemNameDto::name)
        .filter(fileName -> fileName.startsWith("vehicle/" + vehicleId + "/" + IMAGE_FILE_NAME))
        .findFirst();
  }

  public Optional<String> getVehicleImage(List<MinioItemNameDto> allImages, Long vehicleId)
      throws IOException {
    Optional<String> correctFileName = getVehicleImageName(allImages, vehicleId);
    Optional<String> image = Optional.empty();
    if (correctFileName.isPresent()) {
      try (InputStream stream = downloadFile(correctFileName.get())) {
        if (stream != null) {
          BufferedInputStream buffStream = new BufferedInputStream(stream);
          image =
              Optional.of(
                  "data:"
                      + detectMime(buffStream)
                      + ";base64,"
                      + convertInputStreamToBase64(buffStream));
        }
      }
    }
    return image;
  }

  public void addTagsToFile(String fileName, Map<String, String> tagsMap) {
    try (MinioClient minioClient = createMinioClient()) {
      minioClient.setObjectTags(
          SetObjectTagsArgs.builder().bucket(bucket).object(fileName).tags(tagsMap).build());
    } catch (Exception e) {
      System.out.println(e.getMessage());
    }
  }

  private void saveFile(
      MinioClient minioClient,
      String objectName,
      InputStream file,
      long size,
      String contentType,
      Map<String, String> tags)
      throws Exception {
    try {
      minioClient.putObject(
          PutObjectArgs.builder().bucket(bucket).object(objectName).stream(file, size, -1L)
              .contentType(contentType)
              .tags(tags)
              .build());
    } catch (MinioException e) {
      System.out.println("Error occurred: " + e);
      throw e;
    }
  }

  private boolean checkIfBucketExists(MinioClient minioClient) {
    try {
      return minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
    } catch (Exception e) {

      return false;
    }
  }

  private void createBucketIfNotExists(MinioClient minioClient) {
    try {
      boolean found = checkIfBucketExists(minioClient);
      if (!found) {
        minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
      }
    } catch (Exception ignored) {
    }
  }
}
