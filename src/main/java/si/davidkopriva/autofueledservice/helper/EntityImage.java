package si.davidkopriva.autofueledservice.helper;

import static si.davidkopriva.autofueledservice.helper.Converters.convertBase64ToFile;
import static si.davidkopriva.autofueledservice.helper.MimeDetector.getExtensionType;
import static si.davidkopriva.autofueledservice.minio.MinioService.IMAGE_FILE_NAME;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import org.apache.tika.mime.MimeTypeException;
import si.davidkopriva.autofueledservice.minio.MinioService;

public class EntityImage {

  public static void replaceImage(MinioService minioService, String dir, String uiBase64, Long id)
      throws IOException, MimeTypeException {
    minioService
        .getDirFiles(dir + "/" + id + "/")
        .forEach(
            fileName -> {
              minioService.deleteFile(fileName.name());
            });
    uploadImage(minioService, dir, uiBase64, id);
  }

  public static void uploadImage(MinioService minioService, String dir, String uiBase64, Long id)
      throws IOException, MimeTypeException {
    if (uiBase64 != null) {
      String contentType = uiBase64.split(";")[0].split(":")[1];
      String base64String = uiBase64.split(";")[1].split(",")[1];
      File newImage = convertBase64ToFile(base64String);

      minioService.uploadFile(
          new FileInputStream(newImage),
          newImage.length(),
          contentType,
          IMAGE_FILE_NAME + getExtensionType(newImage),
          dir + "/" + id + "/");
    }
  }
}
