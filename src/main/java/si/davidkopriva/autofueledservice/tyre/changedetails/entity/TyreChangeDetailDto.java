package si.davidkopriva.autofueledservice.tyre.changedetails.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.common.MetaDataDto;
import si.davidkopriva.autofueledservice.tyre.tyre.entity.TyreBasicDto;

@Getter
@Setter
@NoArgsConstructor
public class TyreChangeDetailDto extends MetaDataDto {

  private Long id;
  private Long tyreChangeId;
  private TyreBasicDto fromTyre;
  private TyreBasicDto toTyre;

  public TyreChangeDetailDto(TyreChangeDetailEntity tyreChangeDetailEntity) {
    this.id = tyreChangeDetailEntity.getId();
    this.fromTyre = new TyreBasicDto(tyreChangeDetailEntity.getFromTyre());
    this.toTyre = new TyreBasicDto(tyreChangeDetailEntity.getToTyre());
    this.tyreChangeId = tyreChangeDetailEntity.getTyreChange().getId();
  }
}
