package si.davidkopriva.autofueledservice.vehicles.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.severity.entity.SeverityEntity;
import si.davidkopriva.autofueledservice.trip.entity.TripEntity;

@Entity
@Table(name = "vehicle")
@Getter
@Setter
@NoArgsConstructor
public class VehicleEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String make;

  @Column(nullable = false)
  private String model;

  @Column(columnDefinition = "text")
  private String image;

  @Column(name = "created_by")
  private String createdBy;

  @Column(name = "modified_by")
  private String modifiedBy;

  @Column(name = "fuel_type")
  private String fuelType;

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

  @OneToMany(mappedBy = "vehicle")
  private List<SeverityEntity> severityEntities;

  @ManyToMany()
  @JoinTable(
      name = "saved_trip",
      joinColumns = @JoinColumn(name = "vehicle_id"),
      inverseJoinColumns = @JoinColumn(name = "trip_id"))
  private List<TripEntity> savedTrips;

  public VehicleEntity(VehicleDto vehicleDto) {
    this.id = vehicleDto.getId();
    this.make = vehicleDto.getMake();
    this.model = vehicleDto.getModel();

    this.createdBy = vehicleDto.getCreatedBy();
    this.modifiedBy = vehicleDto.getModifiedBy();
    this.fuelType = vehicleDto.getFuelType();
  }
}
