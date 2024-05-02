package si.davidkopriva.autofueledservice.costs.costitem;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import si.davidkopriva.autofueledservice.costs.cost.CostService;
import si.davidkopriva.autofueledservice.costs.cost.entity.CostEntityDto;
import si.davidkopriva.autofueledservice.costs.costitem.entity.CostItemDto;
import si.davidkopriva.autofueledservice.costs.entity.CostItemEntity;

@RestController
@RequestMapping("/api/vehicle/{vehicleId}/costs/cost/{costId}/item")
public class CostItemController {

  private final CostItemRepository costItemRepository;

  @Autowired
  public CostItemController(CostItemRepository costItemRepository) {
    this.costItemRepository = costItemRepository;
  }

  @GetMapping()
  public ResponseEntity<List<CostItemDto>> getAllCostItems(
      @PathVariable long vehicleId, @PathVariable long costId) {
    List<CostItemEntity> costItems = costItemRepository.findAllByPartOfCostId(costId);
    return ResponseEntity.ok(costItems.stream().map(CostItemDto::new).toList());
  }
}
