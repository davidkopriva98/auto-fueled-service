package si.davidkopriva.autofueledservice.tyre.tyre.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.vehicles.entity.VehicleEntity;

@Entity
@Table(name = "tyre")
@Getter
@Setter
@NoArgsConstructor
public class TyreEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String make;

  @Column(nullable = false)
  private String model;

  @Column(nullable = false)
  private String size;

  @Column(nullable = false, name = "distance_driven")
  private int distanceDriven;

  @Column() private String description;

  @Column(nullable = false)
  private String position;

  @Column(nullable = false, name = "on_vehicle")
  private boolean onVehicle;

  @Column(nullable = false)
  private String type;

  @Column(nullable = false)
  private boolean retired;

  @ManyToOne
  @JoinColumn(name = "vehicle_id")
  private VehicleEntity vehicle;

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

  public TyreEntity(TyreDto tyreDto) {
    if (tyreDto.getId() != null) {
      this.id = tyreDto.getId();
    }
    this.make = tyreDto.getMake();
    this.model = tyreDto.getModel();
    this.size = tyreDto.getSize();
    this.distanceDriven = tyreDto.getDistanceDriven();
    this.description = tyreDto.getDescription();
    this.position = tyreDto.getPosition();
    this.onVehicle = tyreDto.isOnVehicle();
    this.type = tyreDto.getType();
    this.retired = tyreDto.isRetired();
    VehicleEntity vehicleEntity = new VehicleEntity();
    vehicleEntity.setId(tyreDto.getVehicleId());
    this.vehicle = vehicleEntity;
    this.modifiedBy = tyreDto.getModifiedBy();
    this.createdBy = tyreDto.getCreatedBy();
  }
}
