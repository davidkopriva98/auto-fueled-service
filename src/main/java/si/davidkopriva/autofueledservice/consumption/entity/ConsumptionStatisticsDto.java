package si.davidkopriva.autofueledservice.consumption.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConsumptionStatisticsDto {
  private Double average;
  private Double median;
  private Double min;
  private Double max;
  private Long minId;
  private Long maxId;
  private Integer numOfStops;
}
