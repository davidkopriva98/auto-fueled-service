package si.davidkopriva.autofueledservice.severity.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SeverityDto {
  private Long id;
  private Double max;
  private Double min;
  private String hex;
  private long vehicleId;

  public SeverityDto(SeverityEntity severityEntity) {
    this.id = severityEntity.getId();
    this.max = severityEntity.getMax();
    this.min = severityEntity.getMin();
    this.hex = severityEntity.getHex();
    this.vehicleId = severityEntity.getVehicle().getId();
  }
}
