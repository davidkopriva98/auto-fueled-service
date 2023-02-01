package si.davidkopriva.autofueledservice.petrolstation.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "petrol_station")
@Getter
@Setter
@NoArgsConstructor
public class PetrolStationEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String brand;

  @Column(columnDefinition = "text")
  private String image;

  public PetrolStationEntity(PetrolStationDto petrolStationDto) {
    if (petrolStationDto.getId() != null) {
      this.id = petrolStationDto.getId();
    }
    this.brand = petrolStationDto.getBrand();
    if (petrolStationDto.getImage() != null) {
      this.image = petrolStationDto.getImage();
    }
  }
}
