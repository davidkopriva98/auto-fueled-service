package si.davidkopriva.autofueledservice.minio;

import jakarta.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

@RestController
@RequestMapping("/api/files/file")
public class MinioController {

  private final MinioService minioService;

  @Autowired
  public MinioController(MinioService minioService) {
    this.minioService = minioService;
  }

  @PostMapping()
  public ResponseEntity<Object> addFile(
      @RequestParam String type, @RequestParam Long id, @RequestParam("file") MultipartFile file) {

    long existingFiles =
        minioService.getDirFiles(type + "/" + id).stream()
            .filter(
                minioItemNameDto ->
                    minioItemNameDto
                        .name()
                        .startsWith(type + "/" + id + "/" + file.getOriginalFilename()))
            .count();
    String fileName = file.getOriginalFilename();
    if (existingFiles > 0L) {
      if (fileName.contains(".")) {
        fileName =
            fileName.substring(0, fileName.lastIndexOf("."))
                + " ("
                + existingFiles
                + ")"
                + fileName.substring(fileName.lastIndexOf("."));
      } else {
        fileName = fileName + " (" + existingFiles + ")";
      }
    }

    return minioService.uploadFile(file, fileName, type + "/" + id);
  }

  @DeleteMapping()
  public ResponseEntity<Object> deleteFile(@RequestParam String fileName) {
    return minioService.deleteFile(fileName);
  }

  @GetMapping()
  public ResponseEntity<StreamingResponseBody> getFile(
      @RequestParam String fileName, HttpServletResponse response) {

    fileName = URLDecoder.decode(fileName, StandardCharsets.UTF_8);

    response.setContentType(MediaType.APPLICATION_OCTET_STREAM.toString());
    response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");

    String finalFileName = fileName;
    StreamingResponseBody stream =
        outputStream -> {
          try (InputStream inputStream = minioService.downloadFile(finalFileName)) {
            inputStream.transferTo(outputStream);
          } catch (Exception e) {
            throw new RuntimeException("Error streaming file", e);
          }
        };

    return ResponseEntity.ok(stream);
  }
}
