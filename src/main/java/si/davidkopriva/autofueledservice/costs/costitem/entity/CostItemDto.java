package si.davidkopriva.autofueledservice.costs.costitem.entity;

import si.davidkopriva.autofueledservice.costs.entity.CostItemEntity;

public record CostItemDto(
    Long id, String name, Double quantity, Double price, Double sumPrice, String description) {

  public CostItemDto(CostItemEntity costItemEntity) {
    this(
        costItemEntity.getId(),
        costItemEntity.getName(),
        costItemEntity.getQuantity(),
        costItemEntity.getPrice(),
        costItemEntity.getSumPrice(),
        costItemEntity.getDescription());
  }
}
