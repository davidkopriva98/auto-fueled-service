package si.davidkopriva.autofueledservice.consumption.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.stop.entity.StopDto;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class ConsumptionDto {

  private Long id;
  private String date;
  private long vehicleId;
  private Integer startKilometres;
  private Integer endKilometres;
  private Integer tripKilometres;
  private double sumLitres;
  private Integer cityDriving;
  private Integer ruralDriving;
  private Integer motorwayDriving;
  private Boolean stuckInQueues;
  private Boolean ecoDriving;
  private Boolean spiritedDriving;
  private Boolean normalDriving;
  private Double consumption;
  private String description;
  private Double sumTotalPrice;
  private boolean firstFuel;
  private List<StopDto> stopDtos;

  private String createdBy;
  private String modifiedBy;
  private String createdAt;
  private String modifiedAt;

  public ConsumptionDto(ConsumptionEntity consumptionEntity) {
    this.id = consumptionEntity.getId();
    this.date = consumptionEntity.getDate().toString();
    this.vehicleId = consumptionEntity.getVehicle().getId();
    this.startKilometres = consumptionEntity.getStartKilometres();
    this.endKilometres = consumptionEntity.getEndKilometres();
    this.tripKilometres = consumptionEntity.getTripKilometres();
    this.sumLitres = consumptionEntity.getSumLitres();
    this.cityDriving = consumptionEntity.getCityDriving();
    this.ruralDriving = consumptionEntity.getRuralDriving();
    this.motorwayDriving = consumptionEntity.getMotorwayDriving();
    this.stuckInQueues = consumptionEntity.getStuckInQueues();
    this.ecoDriving = consumptionEntity.getEcoDriving();
    this.spiritedDriving = consumptionEntity.getSpiritedDriving();
    this.normalDriving = consumptionEntity.getNormalDriving();
    this.consumption = consumptionEntity.getConsumption();
    this.description = consumptionEntity.getDescription();
    this.sumTotalPrice = consumptionEntity.getSumTotalPrice();
    this.firstFuel = consumptionEntity.isFirstFuel();
    if (consumptionEntity.getStopEntities() != null) {
      this.stopDtos = consumptionEntity.getStopEntities().stream().map(StopDto::new).toList();
    }

    this.modifiedBy = consumptionEntity.getModifiedBy();
    this.createdBy = consumptionEntity.getCreatedBy();
    if (consumptionEntity.getModifiedAt() != null) {
      this.modifiedAt = consumptionEntity.getModifiedAt().toString();
    }
    if (consumptionEntity.getCreatedAt() != null) {
      this.createdAt = consumptionEntity.getCreatedAt().toString();
    }
  }
}
