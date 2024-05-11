package si.davidkopriva.autofueledservice.costs.cost.entity;

import java.util.List;
import si.davidkopriva.autofueledservice.minio.entity.MinioItemNameDto;

public record CostDetailsResponseDto(CostEntityDto costEntity, List<MinioItemNameDto> costFiles) {}
