package si.davidkopriva.autofueledservice.petrolstation.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.Date;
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

  @Column(name = "created_by")
  private String createdBy;

  @Column(name = "modified_by")
  private String modifiedBy;

  @Column(
      columnDefinition = "TIMESTAMP WITH TIME ZONE",
      name = "created_at",
      insertable = false,
      updatable = false)
  private OffsetDateTime createdAt;

  @Column(
      columnDefinition = "TIMESTAMP WITH TIME ZONE",
      name = "modified_at",
      insertable = false,
      updatable = false)
  private OffsetDateTime modifiedAt;

  @Column(
      columnDefinition = "DATE",
      name = "last_used",
      insertable = false,
      updatable = false)
  private Date lastUsed;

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
