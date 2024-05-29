package si.davidkopriva.autofueledservice.costs.costserviceitem;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import si.davidkopriva.autofueledservice.costs.costserviceitem.entity.CostServiceItemDto;
import si.davidkopriva.autofueledservice.costs.entity.CostServiceItemEntity;

@RestController
@RequestMapping("/api/vehicle/{vehicleId}/costs/cost/{costId}/service/item")
public class CostServiceItemController {

  private final CostServiceItemRepository costServiceItemRepository;

  @Autowired
  public CostServiceItemController(CostServiceItemRepository costServiceItemRepository) {
    this.costServiceItemRepository = costServiceItemRepository;
  }

  @GetMapping()
  public ResponseEntity<List<CostServiceItemDto>> getAllCostServiceItems(
      @PathVariable long vehicleId, @PathVariable long costId) {
    List<CostServiceItemEntity> costServiceItems = costServiceItemRepository.findAllByPartOfCostId(costId);
    return ResponseEntity.ok(costServiceItems.stream().map(CostServiceItemDto::new).toList());
  }
}
