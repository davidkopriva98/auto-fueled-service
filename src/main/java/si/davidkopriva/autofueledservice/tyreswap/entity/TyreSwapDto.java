package si.davidkopriva.autofueledservice.tyreswap.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.tyre.entity.TyreBasicDto;

@Getter
@Setter
@NoArgsConstructor
public class TyreSwapDto {

    private Long id;
    private Long tyreChangeId;
    private TyreBasicDto fromTyre;
    private TyreBasicDto toTyre;

    public TyreSwapDto(TyreSwapEntity tyreSwapEntity) {
        this.id = tyreSwapEntity.getId();
        this.fromTyre = new TyreBasicDto(tyreSwapEntity.getFromTyre());
        this.toTyre = new TyreBasicDto(tyreSwapEntity.getToTyre());
        this.tyreChangeId = tyreSwapEntity.getTyreChange().getId();
    }
}
