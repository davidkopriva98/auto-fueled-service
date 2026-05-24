package si.davidkopriva.autofueledservice.petrolstation.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@JsonInclude(Include.NON_NULL)
public class PetrolStationBasicDto {

  private long id;
  private String brand;
  private String modifiedAt;

  public PetrolStationBasicDto(PetrolStationEntity petrolStationEntity) {
    this.id = petrolStationEntity.getId();
    this.brand = petrolStationEntity.getBrand();
    if (petrolStationEntity.getModifiedAt() != null) {
      this.modifiedAt = petrolStationEntity.getModifiedAt().toString();
    }
  }
}
