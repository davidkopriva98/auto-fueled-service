package si.davidkopriva.autofueledservice.consumption.entity;

import java.util.List;

public record ConsumptionBasicResponseDto(List<ConsumptionBasicDto> consumptionBasicDtos, int page, int pageSize,
                                          int allCount) {
}
