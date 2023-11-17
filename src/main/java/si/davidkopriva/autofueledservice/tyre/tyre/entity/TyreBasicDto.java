package si.davidkopriva.autofueledservice.tyre.tyre.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class TyreBasicDto {

  private Long id;
  private String make;
  private String model;
  private String type;
  private String position;
  private boolean retired;
  private boolean onVehicle;
  private long vehicleId;

  public TyreBasicDto(TyreEntity tyreEntity) {
    this.id = tyreEntity.getId();
    this.make = tyreEntity.getMake();
    this.model = tyreEntity.getModel();
    this.type = tyreEntity.getType();
    this.vehicleId = tyreEntity.getVehicle().getId();
    this.retired = tyreEntity.isRetired();
    this.onVehicle = tyreEntity.isOnVehicle();
    this.position = tyreEntity.getPosition();
  }
}
