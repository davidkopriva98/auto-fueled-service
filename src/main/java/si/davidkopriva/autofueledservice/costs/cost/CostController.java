package si.davidkopriva.autofueledservice.costs.cost;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import si.davidkopriva.autofueledservice.costs.cost.entity.CostDetailsResponseDto;
import si.davidkopriva.autofueledservice.costs.cost.entity.CostEntityDto;
import si.davidkopriva.autofueledservice.costs.cost.entity.CostsResponseDto;
import si.davidkopriva.autofueledservice.exception.ResourceNotFoundException;
import si.davidkopriva.autofueledservice.minio.MinioService;
import si.davidkopriva.autofueledservice.minio.entity.MinioItemNameDto;

@RestController
@RequestMapping("/api/vehicle/{vehicleId}/costs/cost")
public class CostController {

  private final CostService costService;
  private final MinioService minioService;

  @Autowired
  public CostController(
      @Qualifier("costService") CostService costService, MinioService minioService) {
    this.costService = costService;
    this.minioService = minioService;
  }

  @GetMapping()
  public ResponseEntity<CostsResponseDto> getAllVehiclesCosts(
      @PathVariable long vehicleId,
      @RequestParam(defaultValue = "", required = false) String searchKey,
      @RequestParam(required = false) Integer type,
      @RequestParam int page,
      @RequestParam int pageSize) {
    CostsResponseDto costsResponseDto =
        costService.getAllCostsByVehicle(vehicleId, searchKey, type, page, pageSize);
    return ResponseEntity.ok(costsResponseDto);
  }

  @GetMapping("/{costId}")
  public ResponseEntity<CostDetailsResponseDto> getVehiclesCost(
      @PathVariable long vehicleId, @PathVariable long costId) throws ResourceNotFoundException {
    CostEntityDto cost = costService.getCost(costId);
    List<MinioItemNameDto> items = minioService.getDirFiles("cost/" + costId);
    return ResponseEntity.ok(new CostDetailsResponseDto(cost, items));
  }

  @PostMapping()
  @CacheEvict(value = "vehicleStatistics", allEntries = true)
  public ResponseEntity<CostEntityDto> saveNewCost(
      @PathVariable long vehicleId, @RequestBody CostEntityDto costEntityDto) {
    CostEntityDto savedCost = costService.saveCost(vehicleId, costEntityDto);
    return ResponseEntity.ok(savedCost);
  }

  @PutMapping("/{costId}")
  @CacheEvict(value = "vehicleStatistics", allEntries = true)
  public ResponseEntity<CostEntityDto> updateCost(
      @PathVariable long vehicleId,
      @PathVariable long costId,
      @RequestBody CostEntityDto costEntityDto) {
    CostEntityDto savedCost = costService.updateCost(vehicleId, costId, costEntityDto);
    return ResponseEntity.ok(savedCost);
  }

  @DeleteMapping("/{costId}")
  @CacheEvict(value = "vehicleStatistics", allEntries = true)
  public ResponseEntity<Object> deleteCost(
      @PathVariable long vehicleId, @PathVariable long costId) {
    costService.deleteCost(costId);
    minioService
        .getDirFiles("cost/" + costId)
        .forEach(
            minioItemNameDto -> {
              minioService.deleteFile(minioItemNameDto.name());
            });
    return ResponseEntity.status(HttpStatus.ACCEPTED).build();
  }
}
