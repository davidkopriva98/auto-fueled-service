package si.davidkopriva.autofueledservice.costs.costtype;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import si.davidkopriva.autofueledservice.costs.entity.CostTypeEntity;

@RestController
@RequestMapping("/api/costs/type")
public class CostTypeController {

  private final CostTypeRepository costTypeRepository;

  @Autowired
  public CostTypeController(CostTypeRepository costTypeRepository) {
    this.costTypeRepository = costTypeRepository;
  }

  @GetMapping()
  public ResponseEntity<List<CostTypeEntity>> getAllCostTypes() {
    List<CostTypeEntity> costTypes = costTypeRepository.findAll(Sort.by("name"));

    if (costTypes.isEmpty()) {
      return ResponseEntity.noContent().build();
    }
    return ResponseEntity.ok(costTypes);
  }

  @PostMapping()
  public ResponseEntity<CostTypeEntity> saveNewCostType(
      @RequestBody CostTypeEntity costTypeEntity) {
    CostTypeEntity savedCostTypeEntity = costTypeRepository.save(costTypeEntity);
    return ResponseEntity.ok(savedCostTypeEntity);
  }

  @PutMapping("/{id}")
  private ResponseEntity<CostTypeEntity> updateCostType(
      @RequestBody CostTypeEntity costTypeEntity, @PathVariable Long id) {
    costTypeEntity.setId(id);
    CostTypeEntity savedCostTypeEntity = costTypeRepository.save(costTypeEntity);

    return ResponseEntity.ok(savedCostTypeEntity);
  }

  @DeleteMapping("/{id}")
  private ResponseEntity<java.lang.Object> deleteCostType(@PathVariable Long id) {
    costTypeRepository.deleteById(id);
    return ResponseEntity.ok().build();
  }
}
