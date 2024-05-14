package si.davidkopriva.autofueledservice.consumption.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

@JsonInclude(Include.NON_NULL)
public record ConsumptionBareBoneDto(Long id, String date, Double consumption) {
  public ConsumptionBareBoneDto(ConsumptionEntity consumptionEntity) {
    this(
        consumptionEntity.getId(),
        consumptionEntity.getDate().toString(),
        consumptionEntity.getConsumption());
  }
}
