package si.davidkopriva.autofueledservice.savedroute.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "saved_route")
@Getter
@Setter
@NoArgsConstructor
public class SavedRouteEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String name;

  @Column(name = "city_driving")
  private Integer cityDriving;

  @Column(name = "rural_driving")
  private Integer ruralDriving;

  @Column(name = "motorway_driving")
  private Integer motorwayDriving;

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

  public SavedRouteEntity(SavedRouteDto dto) {
    if (dto.id() != null) {
      this.id = dto.id();
    }
    this.name = dto.name();
    this.cityDriving = dto.cityDriving();
    this.ruralDriving = dto.ruralDriving();
    this.motorwayDriving = dto.motorwayDriving();
  }
}
