package si.davidkopriva.autofueledservice.tyre.changedetails.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.common.MetaDataDto;
import si.davidkopriva.autofueledservice.tyre.tyre.entity.TyreBasicDto;

@Getter
@Setter
@NoArgsConstructor
public class TyreChangeDetailsDto extends MetaDataDto {

  private Long id;
  private Long tyreChangeId;
  private TyreBasicDto fromTyre;
  private TyreBasicDto toTyre;

  public TyreChangeDetailsDto(TyreChangeDetailsEntity tyreChangeDetailsEntity) {
    this.id = tyreChangeDetailsEntity.getId();
    this.fromTyre = new TyreBasicDto(tyreChangeDetailsEntity.getFromTyre());
    this.toTyre = new TyreBasicDto(tyreChangeDetailsEntity.getToTyre());
    this.tyreChangeId = tyreChangeDetailsEntity.getTyreChange().getId();
  }
}
