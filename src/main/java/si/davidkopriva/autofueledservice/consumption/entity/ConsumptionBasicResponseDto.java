package si.davidkopriva.autofueledservice.consumption.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import java.util.List;

@JsonInclude(Include.NON_NULL)
public record ConsumptionBasicResponseDto(
    List<ConsumptionBasicDto> consumptionBasicDtos, int page, int pageSize, int allCount) {}
