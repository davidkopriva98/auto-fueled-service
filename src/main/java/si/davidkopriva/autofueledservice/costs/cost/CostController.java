package si.davidkopriva.autofueledservice.costs.cost;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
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
import si.davidkopriva.autofueledservice.costs.cost.entity.CostEntityDto;
import si.davidkopriva.autofueledservice.costs.cost.entity.CostsResponseDto;
import si.davidkopriva.autofueledservice.exception.ResourceNotFoundException;

@RestController
@RequestMapping("/api/vehicle/{vehicleId}/costs/cost")
public class CostController {

  private final CostService costService;

  @Autowired
  public CostController(@Qualifier("costService") CostService costService) {
    this.costService = costService;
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
  public ResponseEntity<CostEntityDto> getVehiclesCost(
      @PathVariable long vehicleId, @PathVariable long costId) throws ResourceNotFoundException {
    CostEntityDto cost = costService.getCost(costId);
    return ResponseEntity.ok(cost);
  }

  @PostMapping()
  public ResponseEntity<CostEntityDto> saveNewCost(
      @PathVariable long vehicleId, @RequestBody CostEntityDto costEntityDto) {
    CostEntityDto savedCost = costService.saveCost(vehicleId, costEntityDto);
    return ResponseEntity.ok(savedCost);
  }

  @PutMapping("/{costId}")
  public ResponseEntity<CostEntityDto> updateCost(
      @PathVariable long vehicleId,
      @PathVariable long costId,
      @RequestBody CostEntityDto costEntityDto) {
    CostEntityDto savedCost = costService.updateCost(vehicleId, costId, costEntityDto);
    return ResponseEntity.ok(savedCost);
  }

  @DeleteMapping("/{costId}")
  public ResponseEntity<Object> deleteCost(
      @PathVariable long vehicleId, @PathVariable long costId) {
    costService.deleteCost(costId);
    return ResponseEntity.status(HttpStatus.ACCEPTED).build();
  }
}
