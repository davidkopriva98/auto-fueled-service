package si.davidkopriva.autofueledservice.vehicles.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.common.MetaDataDto;
import si.davidkopriva.autofueledservice.minio.entity.MinioItemNameDto;
import si.davidkopriva.autofueledservice.severity.entity.SeverityDto;

@Getter
@Setter
@NoArgsConstructor
@JsonInclude(Include.NON_NULL)
public class VehicleDto extends MetaDataDto {
  private long id;
  private String make;
  private String model;
  private MinioItemNameDto image;

  /** Used for receiving new image from UI */
  private String newImage;

  private boolean replaceImage;

  private String fuelType;
  private List<SeverityDto> severityDtos;
  private boolean archived;

  public VehicleDto(VehicleEntity vehicleEntity) {
    this.id = vehicleEntity.getId();
    this.make = vehicleEntity.getMake();
    this.model = vehicleEntity.getModel();
    this.archived = vehicleEntity.isArchived();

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
