package si.davidkopriva.autofueledservice.petrolstation.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PetrolStationDto {

  private Long id;
  private String brand;
  private String image;

  public PetrolStationDto(PetrolStationEntity petrolStationEntity) {
    this.id = petrolStationEntity.getId();
    this.brand = petrolStationEntity.getBrand();
    this.image = petrolStationEntity.getImage();
  }
}
