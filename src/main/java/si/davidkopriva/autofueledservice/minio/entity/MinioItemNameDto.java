package si.davidkopriva.autofueledservice.minio.entity;

import io.minio.messages.Item;

public record MinioItemNameDto(String name) {
  public MinioItemNameDto(Item item) {
    this(item.objectName());
  }
}
