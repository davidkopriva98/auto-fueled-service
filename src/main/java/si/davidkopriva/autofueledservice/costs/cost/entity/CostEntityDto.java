package si.davidkopriva.autofueledservice.costs.cost.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;
import si.davidkopriva.autofueledservice.costs.costitem.entity.CostItemDto;
import si.davidkopriva.autofueledservice.costs.costserviceitem.entity.CostServiceItemDto;
import si.davidkopriva.autofueledservice.costs.entity.CostEntity;
import si.davidkopriva.autofueledservice.costs.entity.CostTypeEntity;

@JsonInclude(Include.NON_NULL)
public record CostEntityDto(
    Long id,
    String name,
    String location,
    Double latitude,
    Double longitude,
    OffsetDateTime date,
    String description,
    CostTypeEntity costType,
    Double sumPrice,
    Integer odo,
    Double refundAmount,
    String refundDate,
    List<CostItemDto> costItems,
    List<CostServiceItemDto> costServiceItems,
    String createdBy,
    String modifiedBy,
    String createdAt,
    String modifiedAt) {

  public CostEntityDto(CostEntity costEntity) {
    this(
        costEntity.getId(),
        costEntity.getName(),
        costEntity.getLocation(),
        costEntity.getLatLon() != null ? costEntity.getLatLon().x : null,
        costEntity.getLatLon() != null ? costEntity.getLatLon().y : null,
        costEntity.getDate(),
        costEntity.getDescription(),
        costEntity.getCostType(),
        costEntity.getSumPrice(),
        costEntity.getOdo(),
        costEntity.getRefundAmount(),
        costEntity.getRefundDate() != null ? costEntity.getRefundDate().toString() : null,
        costEntity.getCostItems() != null
            ? costEntity.getCostItems().stream().map(CostItemDto::new).toList()
            : Collections.emptyList(),
        costEntity.getCostServiceItems() != null
            ? costEntity.getCostServiceItems().stream().map(CostServiceItemDto::new).toList()
            : Collections.emptyList(),
        costEntity.getCreatedBy(),
        costEntity.getModifiedBy(),
        costEntity.getCreatedAt() != null ? costEntity.getCreatedAt().toString() : null,
        costEntity.getModifiedAt() != null ? costEntity.getModifiedAt().toString() : null);
  }
}
