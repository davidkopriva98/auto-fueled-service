package si.davidkopriva.fuelstatsservice.stop.entity;

import lombok.Getter;

import java.util.List;

@Getter
public class UpdateStopsDto {
  private List<Long> stopIds;
}
