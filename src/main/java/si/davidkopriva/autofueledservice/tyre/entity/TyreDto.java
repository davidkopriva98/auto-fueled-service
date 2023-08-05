package si.davidkopriva.autofueledservice.tyre.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.common.MetaDataDto;

@Getter
@Setter
@NoArgsConstructor
public class TyreDto extends MetaDataDto {

    private Long id;
    private String make;
    private String model;
    private String size;
    private String type;
    private String location;
    private String description;
    private boolean retired;
    private int distanceDriven;
    private long vehicleId;

    public TyreDto(TyreEntity tyreEntity) {
        this.id = tyreEntity.getId();
        this.make = tyreEntity.getMake();
        this.model = tyreEntity.getModel();
        this.size = tyreEntity.getSize();
        this.type = tyreEntity.getType();
        this.location = tyreEntity.getLocation();
        this.description = tyreEntity.getDescription();
        this.distanceDriven = tyreEntity.getDistanceDriven();
        this.vehicleId = tyreEntity.getVehicle().getId();
        this.retired = tyreEntity.isRetired();
        this.createdBy = tyreEntity.getCreatedBy();
        if (tyreEntity.getCreatedAt() != null) {
            this.createdAt = tyreEntity.getCreatedAt().toString();
        }
        this.modifiedBy = tyreEntity.getModifiedBy();
        if (tyreEntity.getModifiedAt() != null) {
            this.modifiedAt = tyreEntity.getModifiedAt().toString();
        }
    }
}
