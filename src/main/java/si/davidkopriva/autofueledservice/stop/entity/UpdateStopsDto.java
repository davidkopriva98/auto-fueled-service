package si.davidkopriva.autofueledservice.stop.entity;

import lombok.Getter;

import java.util.List;

@Getter
public class UpdateStopsDto {
  private List<Long> stopIds;
}
