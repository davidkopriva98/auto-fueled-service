package si.davidkopriva.autofueledservice.trip.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.vehicles.entity.VehicleEntity;

@Entity
@Table(name = "trip")
@Getter
@Setter
@NoArgsConstructor
public class TripEntity {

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

  @Column() private boolean temporary;

  @Column() private String start;

  @Column() private String finish;

  @Column(name = "coming_back")
  private boolean comingBack;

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

  @ManyToMany(mappedBy = "savedTrips")
  private List<VehicleEntity> linkedVehicles;

  public TripEntity(TripDto tripDto) {
    if (tripDto.id() != null) {
      this.id = tripDto.id();
    }
    this.name = tripDto.name();
    this.start = tripDto.start();
    this.finish = tripDto.finish();
    this.comingBack = tripDto.comingBack();
    this.cityDriving = tripDto.cityDriving();
    this.ruralDriving = tripDto.ruralDriving();
    this.motorwayDriving = tripDto.motorwayDriving();
    this.temporary = tripDto.temporary();
  }
}
