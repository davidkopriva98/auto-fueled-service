package si.davidkopriva.autofueledservice.tyre.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.vehicles.entity.VehicleEntity;

import java.time.OffsetDateTime;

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

    @Column(nullable = false)
    private String type;

    @Column(nullable = false)
    private String location;

    @Column(nullable = false, name = "distance_driven")
    private int distanceDriven;

    @Column(nullable = false)
    private boolean retired;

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

    public TyreEntity(TyreDto tyreDto) {
        if (tyreDto.getId() != null) {
            this.id = tyreDto.getId();
        }
        this.make = tyreDto.getMake();
        this.model = tyreDto.getModel();
        this.size = tyreDto.getSize();
        this.type = tyreDto.getType();
        this.location = tyreDto.getLocation();
        this.description = tyreDto.getDescription();
        this.distanceDriven = tyreDto.getDistanceDriven();
        this.retired = tyreDto.isRetired();
        VehicleEntity vehicleEntity = new VehicleEntity();
        vehicleEntity.setId(tyreDto.getVehicleId());
        this.vehicle = vehicleEntity;
        this.modifiedBy = tyreDto.getModifiedBy();
        this.createdBy = tyreDto.getCreatedBy();
    }
}
