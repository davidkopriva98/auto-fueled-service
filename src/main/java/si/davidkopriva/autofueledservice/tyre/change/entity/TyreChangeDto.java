package si.davidkopriva.autofueledservice.tyre.change.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.common.MetaDataDto;
import si.davidkopriva.autofueledservice.tyre.changedetails.entity.TyreChangeDetailDto;

@Getter
@Setter
@NoArgsConstructor
@JsonInclude(Include.NON_NULL)
public class TyreChangeDto extends MetaDataDto {

  private Long id;
  private String date;
  private int odo;
  private int trip;
  private long vehicleId;
  private String description;
  private String location;
  private List<TyreChangeDetailDto> tyreChangeDetails;

  public TyreChangeDto(TyreChangeEntity tyreChangeEntity) {
    this.id = tyreChangeEntity.getId();
    this.date = tyreChangeEntity.getDate().toString();
    this.odo = tyreChangeEntity.getOdo();
    this.trip = tyreChangeEntity.getTrip();
    this.vehicleId = tyreChangeEntity.getVehicle().getId();
    this.description = tyreChangeEntity.getDescription();
    this.location = tyreChangeEntity.getLocation();
    this.createdBy = tyreChangeEntity.getCreatedBy();
    if (tyreChangeEntity.getCreatedAt() != null) {
      this.createdAt = tyreChangeEntity.getCreatedAt().toString();
    }
    this.modifiedBy = tyreChangeEntity.getModifiedBy();
    if (tyreChangeEntity.getModifiedAt() != null) {
      this.modifiedAt = tyreChangeEntity.getModifiedAt().toString();
    }
    this.tyreChangeDetails =
        tyreChangeEntity.getTyreChangeDetails().stream().map(TyreChangeDetailDto::new).toList();
  }
}
