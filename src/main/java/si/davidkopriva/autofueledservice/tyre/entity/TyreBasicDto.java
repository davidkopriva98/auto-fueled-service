package si.davidkopriva.autofueledservice.tyre.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class TyreBasicDto {

    private Long id;
    private String make;
    private String model;
    private String type;
    private String location;
    private boolean retired;
    private long vehicleId;

    public TyreBasicDto(TyreEntity tyreEntity) {
        this.id = tyreEntity.getId();
        this.make = tyreEntity.getMake();
        this.model = tyreEntity.getModel();
        this.type = tyreEntity.getType();
        this.vehicleId = tyreEntity.getVehicle().getId();
        this.retired = tyreEntity.isRetired();
        this.location = tyreEntity.getLocation();
    }
}
