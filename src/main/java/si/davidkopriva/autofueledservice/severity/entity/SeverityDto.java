package si.davidkopriva.autofueledservice.severity.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@JsonInclude(Include.NON_NULL)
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
