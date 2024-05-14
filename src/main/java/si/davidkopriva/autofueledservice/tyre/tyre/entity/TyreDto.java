package si.davidkopriva.autofueledservice.tyre.tyre.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.common.MetaDataDto;

@Getter
@Setter
@JsonInclude(Include.NON_NULL)
@NoArgsConstructor
public class TyreDto extends MetaDataDto {

  private Long id;
  private String make;
  private String model;
  private String size;
  private int distanceDriven;
  private String description;
  private String position;
  private boolean onVehicle;
  private String type;
  private boolean retired;
  private long vehicleId;

  public TyreDto(TyreEntity tyreEntity) {
    this.id = tyreEntity.getId();
    this.make = tyreEntity.getMake();
    this.model = tyreEntity.getModel();
    this.size = tyreEntity.getSize();
    this.distanceDriven = tyreEntity.getDistanceDriven();
    this.description = tyreEntity.getDescription();
    this.position = tyreEntity.getPosition();
    this.onVehicle = tyreEntity.isOnVehicle();
    this.type = tyreEntity.getType();
    this.retired = tyreEntity.isRetired();
    this.vehicleId = tyreEntity.getVehicle().getId();
    this.createdBy = tyreEntity.getCreatedBy();
    if (tyreEntity.getCreatedAt() != null) {
      this.createdAt = tyreEntity.getCreatedAt().toString();
    }
    this.modifiedBy = tyreEntity.getModifiedBy();
    if (tyreEntity.getModifiedAt() != null) {
      this.modifiedAt = tyreEntity.getModifiedAt().toString();
    }
  }
}
