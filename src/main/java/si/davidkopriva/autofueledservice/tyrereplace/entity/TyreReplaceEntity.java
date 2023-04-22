package si.davidkopriva.autofueledservice.tyrereplace.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.tyre.entity.TyreEntity;
import si.davidkopriva.autofueledservice.vehicles.entity.VehicleEntity;

@Entity
@Table(name = "tyre_replace")
@Getter
@Setter
@NoArgsConstructor
public class TyreReplaceEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
  private OffsetDateTime date;

  @Column(nullable = false)
  private int kilometres;

  @ManyToOne
  @JoinColumn(name = "from_tyre_id")
  private TyreEntity fromTyre;

  @ManyToOne
  @JoinColumn(name = "to_tyre_id")
  private TyreEntity toTyre;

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

  public TyreReplaceEntity(TyreReplaceDto tyreReplaceDto) {
    if (tyreReplaceDto.getId() != null) {
      this.id = tyreReplaceDto.getId();
    }
    this.date = OffsetDateTime.parse(tyreReplaceDto.getDate());
    this.kilometres = tyreReplaceDto.getKilometres();
    TyreEntity fromTyre = new TyreEntity();
    fromTyre.setId(tyreReplaceDto.getFromTyre().getId());
    this.fromTyre = fromTyre;
    TyreEntity toTyre = new TyreEntity();
    toTyre.setId(tyreReplaceDto.getToTyre().getId());
    this.toTyre = toTyre;
    VehicleEntity vehicleEntity = new VehicleEntity();
    vehicleEntity.setId(tyreReplaceDto.getVehicleId());
    this.vehicle = vehicleEntity;
    this.description = tyreReplaceDto.getDescription();
    this.modifiedBy = tyreReplaceDto.getModifiedBy();
    this.createdBy = tyreReplaceDto.getCreatedBy();
  }
}
