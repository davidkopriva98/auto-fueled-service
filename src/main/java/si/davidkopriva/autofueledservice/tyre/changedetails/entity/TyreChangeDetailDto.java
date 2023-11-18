package si.davidkopriva.autofueledservice.tyre.changedetails.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.common.MetaDataDto;
import si.davidkopriva.autofueledservice.tyre.tyre.entity.TyreDto;

@Getter
@Setter
@NoArgsConstructor
public class TyreChangeDetailDto extends MetaDataDto {

  private Long id;
  private Long tyreChangeId;
  private TyreDto fromTyre;
  private TyreDto toTyre;

  public TyreChangeDetailDto(TyreChangeDetailEntity tyreChangeDetailEntity) {
    this.id = tyreChangeDetailEntity.getId();
    this.fromTyre = new TyreDto(tyreChangeDetailEntity.getFromTyre());
    this.toTyre = new TyreDto(tyreChangeDetailEntity.getToTyre());
    this.tyreChangeId = tyreChangeDetailEntity.getTyreChange().getId();
  }
}
