package si.davidkopriva.autofueledservice.minio.entity;

import io.minio.messages.Item;
import io.minio.messages.Tags;
import java.util.Map;

public record MinioItemNameDto(String name, Map<String, String> tags, String url) {
  public MinioItemNameDto(Item item, String bucket, Tags tags) {
    this(item.objectName(), tags.get(), String.format("%s/%s", bucket, item.objectName()));
  }
}
