package si.davidkopriva.autofueledservice.consumption.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(Include.NON_NULL)
public class ConsumptionStatisticsDto {
  private Double average;
  private Double median;
  private Double min;
  private Double max;
  private Long minId;
  private Long maxId;
  private Integer numOfStops;
}
