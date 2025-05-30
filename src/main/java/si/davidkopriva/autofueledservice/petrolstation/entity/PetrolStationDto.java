package si.davidkopriva.autofueledservice.petrolstation.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.common.MetaDataDto;
import si.davidkopriva.autofueledservice.minio.entity.MinioItemNameDto;

@Getter
@Setter
@NoArgsConstructor
@JsonInclude(Include.NON_NULL)
public class PetrolStationDto extends MetaDataDto {

  private Long id;
  private String brand;
  private MinioItemNameDto image;

  /** Used for receiving new image from UI */
  private String newImage;

  private boolean replaceImage;

  public PetrolStationDto(PetrolStationEntity petrolStationEntity) {
    this.id = petrolStationEntity.getId();
    this.brand = petrolStationEntity.getBrand();

    this.modifiedBy = petrolStationEntity.getModifiedBy();
    this.createdBy = petrolStationEntity.getCreatedBy();
    if (petrolStationEntity.getModifiedAt() != null) {
      this.modifiedAt = petrolStationEntity.getModifiedAt().toString();
    }
    if (petrolStationEntity.getCreatedAt() != null) {
      this.createdAt = petrolStationEntity.getCreatedAt().toString();
    }
  }
}
