package si.davidkopriva.autofueledservice.tyrereplace;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import si.davidkopriva.autofueledservice.exception.ResourceNotFoundException;
import si.davidkopriva.autofueledservice.tyrereplace.entity.TyreReplaceDto;
import si.davidkopriva.autofueledservice.tyrereplace.entity.TyreReplaceEntity;

@RestController
@RequestMapping("/api/vehicle/{vehicleId}/tyre-replace")
public class TyreReplaceController {

  private final TyreReplaceRepository tyreReplaceRepository;

  @Autowired
  public TyreReplaceController(TyreReplaceRepository tyreReplaceRepository) {
    this.tyreReplaceRepository = tyreReplaceRepository;
  }

  @GetMapping("/{tyreReplaceId}")
  public TyreReplaceDto getTyreReplace(@PathVariable long vehicleId, @PathVariable long tyreReplaceId)
      throws ResourceNotFoundException {
    TyreReplaceEntity tyreReplaceEntity =
        tyreReplaceRepository
            .findById(tyreReplaceId)
            .orElseThrow(() -> new ResourceNotFoundException("Tyre replace not found"));
    return new TyreReplaceDto(tyreReplaceEntity);
  }

  @GetMapping()
  public List<TyreReplaceDto> getAllTyreReplaces(@PathVariable long vehicleId) {
    return tyreReplaceRepository.findByVehicleId(vehicleId).stream()
        .map(TyreReplaceDto::new)
        .toList();
  }

  @PostMapping()
  public ResponseEntity<Long> saveNewTyreReplace(@PathVariable long vehicleId, @RequestBody TyreReplaceDto tyreReplaceDto) {
    tyreReplaceDto.setVehicleId(vehicleId);
    TyreReplaceEntity tyreEntity =
        tyreReplaceRepository.save(new TyreReplaceEntity(tyreReplaceDto));
    return ResponseEntity.status(HttpStatus.CREATED).body(tyreEntity.getId());
  }

  @PutMapping("/{tyreReplaceId}")
  public ResponseEntity<Long> updateTyreReplace(@PathVariable long vehicleId,
      @PathVariable long tyreReplaceId, @RequestBody TyreReplaceDto tyreReplaceDto) {
    tyreReplaceDto.setId(tyreReplaceId);
    tyreReplaceDto.setVehicleId(vehicleId);

    TyreReplaceEntity tyreReplaceEntity = new TyreReplaceEntity(tyreReplaceDto);

    TyreReplaceEntity updated = tyreReplaceRepository.save(tyreReplaceEntity);
    return ResponseEntity.status(HttpStatus.OK).body(updated.getId());
  }
}
