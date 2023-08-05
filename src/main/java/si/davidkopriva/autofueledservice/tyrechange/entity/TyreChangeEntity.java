package si.davidkopriva.autofueledservice.tyrechange.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.tyreswap.entity.TyreSwapEntity;
import si.davidkopriva.autofueledservice.vehicles.entity.VehicleEntity;

import java.time.OffsetDateTime;
import java.util.List;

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

    @Column(nullable = false)
    private int kilometres;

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

    @OneToMany(mappedBy = "tyreChange")
    private List<TyreSwapEntity> tyreSwaps;

    public TyreChangeEntity(TyreChangeDto tyreChangeDto) {
        if (tyreChangeDto.getId() != null) {
            this.id = tyreChangeDto.getId();
        }
        this.date = OffsetDateTime.parse(tyreChangeDto.getDate());
        this.kilometres = tyreChangeDto.getKilometres();
        VehicleEntity vehicleEntity = new VehicleEntity();
        vehicleEntity.setId(tyreChangeDto.getVehicleId());
        this.vehicle = vehicleEntity;

        this.tyreSwaps = tyreChangeDto.getTyreSwaps().stream().map(TyreSwapEntity::new).toList();

        this.description = tyreChangeDto.getDescription();
        this.modifiedBy = tyreChangeDto.getModifiedBy();
        this.createdBy = tyreChangeDto.getCreatedBy();
    }
}
