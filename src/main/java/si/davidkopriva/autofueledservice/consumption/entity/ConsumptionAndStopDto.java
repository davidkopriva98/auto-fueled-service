package si.davidkopriva.autofueledservice.consumption.entity;

import si.davidkopriva.autofueledservice.stop.entity.StopDto;

import java.util.List;

public record ConsumptionAndStopDto(ConsumptionDto consumptionDto, StopDto stopDto, List<Long> danglingStopIds) {
}
