package si.davidkopriva.autofueledservice.tyrereplace.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.common.MetaDataDto;
import si.davidkopriva.autofueledservice.tyre.entity.TyreBasicDto;

@Getter
@Setter
@NoArgsConstructor
public class TyreReplaceDto extends MetaDataDto {

  private Long id;
  private String date;
  private int kilometres;
  private TyreBasicDto fromTyre;
  private TyreBasicDto toTyre;
  private long vehicleId;
  private String description;

  public TyreReplaceDto(TyreReplaceEntity tyreReplaceEntity) {
    this.id = tyreReplaceEntity.getId();
    this.date = tyreReplaceEntity.getDate().toString();
    this.kilometres = tyreReplaceEntity.getKilometres();
    this.fromTyre = new TyreBasicDto(tyreReplaceEntity.getFromTyre());
    this.toTyre = new TyreBasicDto(tyreReplaceEntity.getToTyre());
    this.vehicleId = tyreReplaceEntity.getVehicle().getId();
    this.description = tyreReplaceEntity.getDescription();
    this.createdBy = tyreReplaceEntity.getCreatedBy();
    if (tyreReplaceEntity.getCreatedAt() != null) {
      this.createdAt = tyreReplaceEntity.getCreatedAt().toString();
    }
    this.modifiedBy = tyreReplaceEntity.getModifiedBy();
    if (tyreReplaceEntity.getModifiedAt() != null) {
      this.modifiedAt = tyreReplaceEntity.getModifiedAt().toString();
    }
  }
}
