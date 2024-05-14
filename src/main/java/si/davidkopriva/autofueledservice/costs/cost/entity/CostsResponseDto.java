package si.davidkopriva.autofueledservice.costs.cost.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import java.util.List;
import si.davidkopriva.autofueledservice.consumption.entity.ConsumptionBasicDto;

@JsonInclude(Include.NON_NULL)
public record CostsResponseDto(
    List<CostEntityDto> costs, int page, int pageSize, int currentCount, int allCount) {}
