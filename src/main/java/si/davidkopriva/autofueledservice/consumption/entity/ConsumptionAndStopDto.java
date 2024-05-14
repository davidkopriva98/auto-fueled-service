package si.davidkopriva.autofueledservice.consumption.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import si.davidkopriva.autofueledservice.stop.entity.StopDto;

import java.util.List;

@JsonInclude(Include.NON_NULL)
public record ConsumptionAndStopDto(
    ConsumptionDto consumptionDto, StopDto stopDto, List<Long> danglingStopIds) {}
