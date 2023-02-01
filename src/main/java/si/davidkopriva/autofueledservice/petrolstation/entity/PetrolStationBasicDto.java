package si.davidkopriva.autofueledservice.petrolstation.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PetrolStationBasicDto {

  private long id;
  private String brand;

  public PetrolStationBasicDto(PetrolStationEntity petrolStationEntity) {
    this.id = petrolStationEntity.getId();
    this.brand = petrolStationEntity.getBrand();
  }
}
