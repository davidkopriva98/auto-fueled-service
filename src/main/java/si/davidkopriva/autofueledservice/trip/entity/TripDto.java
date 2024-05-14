package si.davidkopriva.autofueledservice.trip.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.common.MetaDataDto;

@Getter
@Setter
@NoArgsConstructor
@JsonInclude(Include.NON_NULL)
public class TripDto extends MetaDataDto {

  private Long id;
  private Integer cityDriving;
  private Integer ruralDriving;
  private Integer motorwayDriving;
  private String description;
  private long vehicleId;

  public TripDto(TripEntity tripEntity) {
    this.id = tripEntity.getId();
    this.cityDriving = tripEntity.getCityDriving();
    this.ruralDriving = tripEntity.getRuralDriving();
    this.motorwayDriving = tripEntity.getMotorwayDriving();
    this.description = tripEntity.getDescription();
    this.vehicleId = tripEntity.getVehicle().getId();
    this.createdBy = tripEntity.getCreatedBy();
    if (tripEntity.getCreatedAt() != null) {
      this.createdAt = tripEntity.getCreatedAt().toString();
    }
    this.modifiedBy = tripEntity.getModifiedBy();
    if (tripEntity.getModifiedAt() != null) {
      this.modifiedAt = tripEntity.getModifiedAt().toString();
    }
  }
}
