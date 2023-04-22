package si.davidkopriva.autofueledservice.tyre;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import si.davidkopriva.autofueledservice.exception.ResourceNotFoundException;
import si.davidkopriva.autofueledservice.tyre.entity.TyreDto;
import si.davidkopriva.autofueledservice.tyre.entity.TyreEntity;

@RestController
@RequestMapping("/api/vehicle/{vehicleId}/tyre")
public class TyreController {

  private final TyreRepository tyreRepository;

  @Autowired
  public TyreController(TyreRepository tyreRepository) {
    this.tyreRepository = tyreRepository;
  }

  @GetMapping("/{tyreId}")
  public TyreDto getTyre(@PathVariable long vehicleId, @PathVariable long tyreId) throws ResourceNotFoundException {
    TyreEntity tyreEntity =
        tyreRepository
            .findById(tyreId)
            .orElseThrow(() -> new ResourceNotFoundException("Tyre not found"));
    return new TyreDto(tyreEntity);
  }

  @GetMapping()
  public List<TyreDto> getAllTyres(@PathVariable long vehicleId) {
    return tyreRepository.findByVehicleId(vehicleId).stream().map(TyreDto::new).toList();
  }

  @PostMapping()
  public TyreDto saveNewTyre(@PathVariable long vehicleId, @RequestBody TyreDto tyreDto) {
    tyreDto.setVehicleId(vehicleId);
    TyreEntity tyreEntity = tyreRepository.save(new TyreEntity(tyreDto));
    return new TyreDto(tyreEntity);
  }

  @PutMapping("/{tyreId}")
  public TyreDto updateTyre(@PathVariable long vehicleId, @PathVariable long tyreId, @RequestBody TyreDto tyreDto) {
    tyreDto.setVehicleId(vehicleId);
    tyreDto.setId(tyreId);
    
    TyreEntity tyreEntity = new TyreEntity(tyreDto);

    TyreEntity updated = tyreRepository.save(tyreEntity);
    return new TyreDto(updated);
  }

  @PatchMapping("/{tyreId}")
  public TyreDto updateTyreDistanceDriven(@PathVariable long vehicleId, @PathVariable long tyreId, @RequestParam int distanceDriven)throws ResourceNotFoundException {
    TyreEntity tyre = tyreRepository
            .findById(tyreId)
            .orElseThrow(() -> new ResourceNotFoundException("Tyre not found"));
    tyre.setDistanceDriven(tyre.getDistanceDriven() + distanceDriven);
    TyreEntity updated = tyreRepository.save(tyre);
    return new TyreDto(updated);
  }
}
