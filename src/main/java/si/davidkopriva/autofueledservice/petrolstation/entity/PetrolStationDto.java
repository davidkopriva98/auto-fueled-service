package si.davidkopriva.autofueledservice.petrolstation.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.common.MetaDataDto;

@Getter
@Setter
@NoArgsConstructor
public class PetrolStationDto extends MetaDataDto {

  private Long id;
  private String brand;
  private String image;

  public PetrolStationDto(PetrolStationEntity petrolStationEntity) {
    this.id = petrolStationEntity.getId();
    this.brand = petrolStationEntity.getBrand();
    this.image = petrolStationEntity.getImage();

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
