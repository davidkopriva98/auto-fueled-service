package si.davidkopriva.autofueledservice.costs.cost.entity;

import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;
import org.postgresql.geometric.PGpoint;
import si.davidkopriva.autofueledservice.costs.costitem.entity.CostItemDto;
import si.davidkopriva.autofueledservice.costs.entity.CostEntity;
import si.davidkopriva.autofueledservice.costs.entity.CostTypeEntity;

public record CostEntityDto(
    Long id,
    String name,
    String location,
    PGpoint latLon,
    OffsetDateTime date,
    String description,
    CostTypeEntity costType,
    Double sumPrice,
    Integer odo,
    List<CostItemDto> costItems) {

  public CostEntityDto(CostEntity costEntity) {
    this(
        costEntity.getId(),
        costEntity.getName(),
        costEntity.getLocation(),
        costEntity.getLatLon(),
        costEntity.getDate(),
        costEntity.getDescription(),
        costEntity.getCostType(),
        costEntity.getSumPrice(),
        costEntity.getOdo(),
        costEntity.getCostItems() != null
            ? costEntity.getCostItems().stream().map(CostItemDto::new).toList()
            : Collections.emptyList());
  }
}
