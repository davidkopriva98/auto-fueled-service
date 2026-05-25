package si.davidkopriva.autofueledservice.vehicles.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.routes.entity.RouteEntity;
import si.davidkopriva.autofueledservice.severity.entity.SeverityEntity;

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

  @Column(name = "image_modified_at")
  private OffsetDateTime imageModifiedAt;

  @OneToMany(mappedBy = "vehicle", fetch = FetchType.EAGER)
  private List<SeverityEntity> severityEntities;

  @ManyToMany(fetch = FetchType.LAZY)
  @JoinTable(
      name = "linked_routes",
      joinColumns = @JoinColumn(name = "vehicle_id"),
      inverseJoinColumns = @JoinColumn(name = "route_id"))
  private List<RouteEntity> savedRoutes;

  @Column(name = "archived", nullable = false)
  private boolean archived = false;

  public VehicleEntity(VehicleDto vehicleDto) {
    if (vehicleDto.getId() != null && vehicleDto.getId() != 0) {
      this.id = vehicleDto.getId();
    }
    this.make = vehicleDto.getMake();
    this.model = vehicleDto.getModel();

    this.createdBy = vehicleDto.getCreatedBy();
    this.modifiedBy = vehicleDto.getModifiedBy();
    this.fuelType = vehicleDto.getFuelType();
    this.archived = vehicleDto.isArchived();
  }
}
