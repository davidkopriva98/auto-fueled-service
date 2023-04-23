package si.davidkopriva.autofueledservice.trip.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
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

  @Column(name = "city_driving")
  private Integer cityDriving;

  @Column(name = "rural_driving")
  private Integer ruralDriving;

  @Column(name = "motorway_driving")
  private Integer motorwayDriving;

  @ManyToOne
  @JoinColumn(name = "vehicle_id")
  private VehicleEntity vehicle;

  @Column()
  private String description;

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

  public TripEntity(TripDto tripDto) {
    if (tripDto.getId() != null) {
      this.id = tripDto.getId();
    }
    this.cityDriving = tripDto.getCityDriving();
    this.ruralDriving = tripDto.getRuralDriving();
    this.motorwayDriving = tripDto.getMotorwayDriving();
    this.description = tripDto.getDescription();
    VehicleEntity vehicleEntity = new VehicleEntity();
    vehicleEntity.setId(tripDto.getVehicleId());
    this.vehicle = vehicleEntity;
    this.modifiedBy = tripDto.getModifiedBy();
    this.createdBy = tripDto.getCreatedBy();
  }
}
