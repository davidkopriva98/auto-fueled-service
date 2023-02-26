package si.davidkopriva.autofueledservice.vehicles.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.severity.entity.SeverityDto;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class VehicleDto {
  private long id;
  private String make;
  private String model;
  private String image;

  private String createdBy;
  private String modifiedBy;
  private String createdAt;
  private String modifiedAt;
  private String fuelType;
  private List<SeverityDto> severityDtos;

  public VehicleDto(VehicleEntity vehicleEntity) {
    this.id = vehicleEntity.getId();
    this.make = vehicleEntity.getMake();
    this.model = vehicleEntity.getModel();
    this.image = vehicleEntity.getImage();

    this.modifiedBy = vehicleEntity.getModifiedBy();
    this.createdBy = vehicleEntity.getCreatedBy();

    if (vehicleEntity.getModifiedAt() != null) {
      this.modifiedAt = vehicleEntity.getModifiedAt().toString();
    }
    if (vehicleEntity.getCreatedAt() != null) {
      this.createdAt = vehicleEntity.getCreatedAt().toString();
    }
    if (vehicleEntity.getFuelType() != null) {
      this.fuelType = vehicleEntity.getFuelType();
    }
    if (vehicleEntity.getSeverityEntities() != null
        && !vehicleEntity.getSeverityEntities().isEmpty()) {
      this.severityDtos =
          vehicleEntity.getSeverityEntities().stream().map(SeverityDto::new).toList();
    }
  }
}
