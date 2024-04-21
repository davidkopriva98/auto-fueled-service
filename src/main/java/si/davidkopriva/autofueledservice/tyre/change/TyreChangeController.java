package si.davidkopriva.autofueledservice.tyre.change;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import si.davidkopriva.autofueledservice.exception.ResourceNotFoundException;
import si.davidkopriva.autofueledservice.tyre.change.entity.TyreChangeDto;
import si.davidkopriva.autofueledservice.tyre.change.entity.TyreChangeEntity;

@RestController
@RequestMapping("/api/vehicle/{vehicleId}/tyre-change")
public class TyreChangeController {
  private final AdvancedTyreChangeService advancedTyreChangeService;

  @Autowired
  public TyreChangeController(
      @Qualifier("advancedTyreChange") AdvancedTyreChangeService advancedTyreChangeService) {
    this.advancedTyreChangeService = advancedTyreChangeService;
  }

  @GetMapping("/{tyreChangeId}")
  public TyreChangeDto getTyreChange(@PathVariable long vehicleId, @PathVariable long tyreChangeId)
      throws ResourceNotFoundException {
    return advancedTyreChangeService.getTyreChange(tyreChangeId);
  }

  @GetMapping()
  public List<TyreChangeDto> getAllTyreChanges(@PathVariable long vehicleId) {
    return advancedTyreChangeService.getAllTyreChanges(vehicleId);
  }

  @PostMapping()
  public ResponseEntity<Long> saveNewTyreChange(
      @PathVariable long vehicleId, @RequestBody TyreChangeDto tyreChangeDto)
      throws ResourceNotFoundException {

    TyreChangeEntity tyreChangeEntity =
        advancedTyreChangeService.createNewTyreChange(vehicleId, tyreChangeDto);

    return ResponseEntity.status(HttpStatus.CREATED).body(tyreChangeEntity.getId());
  }

  @PutMapping("/{tyreChangeId}")
  public ResponseEntity<Long> updateTyreChange(
      @PathVariable long vehicleId,
      @PathVariable long tyreChangeId,
      @RequestBody TyreChangeDto tyreChangeDto)
      throws ResourceNotFoundException {
    tyreChangeDto.setId(tyreChangeId);
    tyreChangeDto.setVehicleId(vehicleId);

    TyreChangeEntity updated = advancedTyreChangeService.updateTyreChange(tyreChangeDto);

    return ResponseEntity.status(HttpStatus.CREATED).body(updated.getId());
  }
}
