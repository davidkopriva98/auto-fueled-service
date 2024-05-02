package si.davidkopriva.autofueledservice.costs.cost.entity;

import java.util.List;
import si.davidkopriva.autofueledservice.consumption.entity.ConsumptionBasicDto;

public record CostsResponseDto(
    List<CostEntityDto> costs, int page, int pageSize, int currentCount, int allCount) {}
