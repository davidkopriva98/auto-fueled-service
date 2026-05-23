package si.davidkopriva.autofueledservice.vehicles.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.severity.entity.SeverityDto;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class VehicleBasicDto {
  private long id;
  private String make;
  private String model;

  private String fuelType;
  private List<SeverityDto> severityDtos;
  private boolean archived;

  public VehicleBasicDto(VehicleEntity vehicleEntity) {
    this.id = vehicleEntity.getId();
    this.make = vehicleEntity.getMake();
    this.model = vehicleEntity.getModel();
    this.archived = vehicleEntity.isArchived();

    if (vehicleEntity.getFuelType() != null) {
      this.fuelType = vehicleEntity.getFuelType();
    }
    if (!vehicleEntity.getSeverityEntities().isEmpty()) {
      this.severityDtos =
          vehicleEntity.getSeverityEntities().stream().map(SeverityDto::new).toList();
    }
  }
}
