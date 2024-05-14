package si.davidkopriva.autofueledservice.costs.cost.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import java.util.List;
import si.davidkopriva.autofueledservice.minio.entity.MinioItemNameDto;

@JsonInclude(Include.NON_NULL)
public record CostDetailsResponseDto(CostEntityDto costEntity, List<MinioItemNameDto> costFiles) {}
