package si.davidkopriva.autofueledservice.helper;

import static si.davidkopriva.autofueledservice.helper.MimeDetector.getExtensionType;
import static si.davidkopriva.autofueledservice.minio.MinioService.IMAGE_FILE_NAME;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;
import org.apache.tika.mime.MimeTypeException;

public class Converters {
  public static byte[] convertInputStreamToByteArray(InputStream inputStream) throws IOException {
    ByteArrayOutputStream buffer = new ByteArrayOutputStream();
    int nRead;
    byte[] data = new byte[16384]; // Adjust buffer size as needed

    while ((nRead = inputStream.read(data, 0, data.length)) != -1) {
      buffer.write(data, 0, nRead);
    }

    buffer.flush();
    return buffer.toByteArray();
  }

  public static String convertInputStreamToBase64(InputStream inputStream) throws IOException {
    return Base64.getEncoder().encodeToString(convertInputStreamToByteArray(inputStream));
  }

  public static File convertBase64ToFile(String base64) throws IOException, MimeTypeException {
    final String tempDir = System.getProperty("java.io.tmpdir");
    byte[] byteArray = Base64.getDecoder().decode(base64);
    String filePath = tempDir + "/" + IMAGE_FILE_NAME + getExtensionType(byteArray);

    FileOutputStream fileOutputStream = new FileOutputStream(filePath);
    fileOutputStream.write(byteArray);
    fileOutputStream.close();

    return new File(filePath);
  }
}
