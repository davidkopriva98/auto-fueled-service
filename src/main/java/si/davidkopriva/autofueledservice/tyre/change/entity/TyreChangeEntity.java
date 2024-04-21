package si.davidkopriva.autofueledservice.tyre.change.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.tyre.changedetails.entity.TyreChangeDetailEntity;
import si.davidkopriva.autofueledservice.vehicles.entity.VehicleEntity;

@Entity
@Table(name = "tyre_change")
@Getter
@Setter
@NoArgsConstructor
public class TyreChangeEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
  private OffsetDateTime date;

  @Column() private String description;

  @Column(nullable = false)
  private int odo;

  @Column(nullable = false)
  private int trip;

  @Column private String location;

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

  @OneToMany(mappedBy = "tyreChange")
  private List<TyreChangeDetailEntity> tyreChangeDetails;

  public TyreChangeEntity(TyreChangeDto tyreChangeDto) {
    if (tyreChangeDto.getId() != null) {
      this.id = tyreChangeDto.getId();
    }
    this.date = OffsetDateTime.parse(tyreChangeDto.getDate());
    this.odo = tyreChangeDto.getOdo();
    this.trip = tyreChangeDto.getTrip();
    this.location = tyreChangeDto.getLocation();
    VehicleEntity vehicleEntity = new VehicleEntity();
    vehicleEntity.setId(tyreChangeDto.getVehicleId());
    this.vehicle = vehicleEntity;

    this.tyreChangeDetails =
        tyreChangeDto.getTyreChangeDetails().stream().map(TyreChangeDetailEntity::new).toList();

    this.description = tyreChangeDto.getDescription();
    this.modifiedBy = tyreChangeDto.getModifiedBy();
    this.createdBy = tyreChangeDto.getCreatedBy();
  }
}
