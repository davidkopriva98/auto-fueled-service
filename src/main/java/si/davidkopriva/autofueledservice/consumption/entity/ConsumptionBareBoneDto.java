package si.davidkopriva.autofueledservice.consumption.entity;

public record ConsumptionBareBoneDto(Long id, String date, Double consumption) {

    public ConsumptionBareBoneDto(ConsumptionEntity consumptionEntity) {
        this(consumptionEntity.getId(), consumptionEntity.getDate().toString(), consumptionEntity.getConsumption());
    }
}
