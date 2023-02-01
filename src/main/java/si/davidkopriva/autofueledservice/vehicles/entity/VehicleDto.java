package si.davidkopriva.autofueledservice.vehicles.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class VehicleDto {
  private long id;
  private String make;
  private String model;

  public VehicleDto(VehicleEntity vehicleEntity) {
    this.id = vehicleEntity.getId();
    this.make = vehicleEntity.getMake();
    this.model = vehicleEntity.getModel();
  }
}
