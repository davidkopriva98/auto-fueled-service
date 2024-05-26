package si.davidkopriva.autofueledservice.costs.costserviceitem.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import si.davidkopriva.autofueledservice.costs.entity.CostServiceItemEntity;

@JsonInclude(Include.NON_NULL)
public record CostServiceItemDto(
    Long id, String type, String name, Double quantity, String description) {

  public CostServiceItemDto(CostServiceItemEntity costServiceItemEntity) {
    this(
        costServiceItemEntity.getId(),
        costServiceItemEntity.getType(),
        costServiceItemEntity.getName(),
        costServiceItemEntity.getQuantity(),
        costServiceItemEntity.getDescription());
  }
}
