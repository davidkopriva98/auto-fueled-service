package si.davidkopriva.autofueledservice.tyrechange.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.common.MetaDataDto;
import si.davidkopriva.autofueledservice.tyreswap.entity.TyreSwapDto;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class TyreChangeDto extends MetaDataDto {

    private Long id;
    private String date;
    private int kilometres;
    private long vehicleId;
    private String description;
    private List<TyreSwapDto> tyreSwaps;

    public TyreChangeDto(TyreChangeEntity tyreChangeEntity) {
        this.id = tyreChangeEntity.getId();
        this.date = tyreChangeEntity.getDate().toString();
        this.kilometres = tyreChangeEntity.getKilometres();
        this.vehicleId = tyreChangeEntity.getVehicle().getId();
        this.description = tyreChangeEntity.getDescription();
        this.createdBy = tyreChangeEntity.getCreatedBy();
        if (tyreChangeEntity.getCreatedAt() != null) {
            this.createdAt = tyreChangeEntity.getCreatedAt().toString();
        }
        this.modifiedBy = tyreChangeEntity.getModifiedBy();
        if (tyreChangeEntity.getModifiedAt() != null) {
            this.modifiedAt = tyreChangeEntity.getModifiedAt().toString();
        }
        this.tyreSwaps = tyreChangeEntity.getTyreSwaps().stream().map(TyreSwapDto::new).toList();
    }
}
