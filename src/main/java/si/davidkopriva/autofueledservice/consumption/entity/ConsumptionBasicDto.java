package si.davidkopriva.autofueledservice.consumption.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.stop.entity.StopBasicDto;

@Getter
@Setter
@NoArgsConstructor
@JsonInclude(Include.NON_NULL)
public class ConsumptionBasicDto {

  private Long id;
  private String date;
  private long vehicleId;
  private Integer startKilometres;
  private Integer endKilometres;
  private Integer tripKilometres;
  private Integer cityDriving;
  private Integer ruralDriving;
  private Integer motorwayDriving;
  private Boolean stuckInQueues;
  private Boolean ecoDriving;
  private Boolean spiritedDriving;
  private Boolean normalDriving;
  private Boolean roofBox;
  private Double consumption;
  private boolean firstFuel;
  private List<StopBasicDto> stopDtos;

  public ConsumptionBasicDto(ConsumptionEntity consumptionEntity) {
    this.id = consumptionEntity.getId();
    this.date = consumptionEntity.getDate().toString();
    this.vehicleId = consumptionEntity.getVehicle().getId();
    this.startKilometres = consumptionEntity.getStartKilometres();
    this.endKilometres = consumptionEntity.getEndKilometres();
    this.tripKilometres = consumptionEntity.getTripKilometres();
    this.cityDriving = consumptionEntity.getCityDriving();
    this.ruralDriving = consumptionEntity.getRuralDriving();
    this.motorwayDriving = consumptionEntity.getMotorwayDriving();
    this.stuckInQueues = consumptionEntity.getStuckInQueues();
    this.ecoDriving = consumptionEntity.getEcoDriving();
    this.spiritedDriving = consumptionEntity.getSpiritedDriving();
    this.normalDriving = consumptionEntity.getNormalDriving();
    this.roofBox = consumptionEntity.getRoofBox();
    this.consumption = consumptionEntity.getConsumption();
    this.firstFuel = consumptionEntity.isFirstFuel();
    if (consumptionEntity.getStopEntities() != null) {
      this.stopDtos = consumptionEntity.getStopEntities().stream().map(StopBasicDto::new).toList();
    }
  }
}
