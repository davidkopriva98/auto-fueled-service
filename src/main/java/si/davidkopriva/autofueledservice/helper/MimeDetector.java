package si.davidkopriva.autofueledservice.helper;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import org.apache.tika.Tika;
import org.apache.tika.mime.MimeType;
import org.apache.tika.mime.MimeTypeException;
import org.apache.tika.mime.MimeTypes;

public class MimeDetector {
  public static String detectMime(byte[] data) {
    Tika tika = new Tika();
    return tika.detect(data);
  }

  public static String detectMime(File file) throws IOException {
    Tika tika = new Tika();
    return tika.detect(file);
  }

  public static String detectMime(InputStream inputStream) throws IOException {
    Tika tika = new Tika();
    return tika.detect(inputStream);
  }

  public static String getExtensionType(String contentType) throws MimeTypeException {
    MimeTypes allTypes = MimeTypes.getDefaultMimeTypes();
    MimeType type = allTypes.forName(contentType);
    return type.getExtension();
  }

  public static String getExtensionType(byte[] data) throws MimeTypeException {
    String mimeType = detectMime(data);
    MimeTypes allTypes = MimeTypes.getDefaultMimeTypes();
    MimeType type = allTypes.forName(mimeType);
    return type.getExtension();
  }

  public static String getExtensionType(File file) throws MimeTypeException, IOException {
    String mimeType = detectMime(file);
    MimeTypes allTypes = MimeTypes.getDefaultMimeTypes();
    MimeType type = allTypes.forName(mimeType);
    return type.getExtension();
  }
}
