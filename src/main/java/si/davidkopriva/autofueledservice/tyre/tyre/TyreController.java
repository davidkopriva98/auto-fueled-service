package si.davidkopriva.autofueledservice.tyre.tyre;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.*;
import si.davidkopriva.autofueledservice.exception.ResourceNotFoundException;
import si.davidkopriva.autofueledservice.tyre.tyre.entity.TyreDto;
import si.davidkopriva.autofueledservice.tyre.tyre.entity.TyresResponseDto;

@RestController
@RequestMapping("/api/vehicle/{vehicleId}/tyre")
public class TyreController {

  private final TyreService tyreService;

  @Autowired
  public TyreController(@Qualifier("simpleTyre") TyreService tyreService) {
    this.tyreService = tyreService;
  }

  @GetMapping("/{tyreId}")
  public TyreDto getTyre(@PathVariable long vehicleId, @PathVariable long tyreId)
      throws ResourceNotFoundException {
    return tyreService.getTyre(tyreId);
  }

  @GetMapping()
  public TyresResponseDto getAllTyres(@PathVariable long vehicleId) {
    return tyreService.getAllTyres(vehicleId);
  }

  @PostMapping()
  @CacheEvict(value = "vehicleStatistics", allEntries = true)
  public List<TyreDto> saveNewTyre(@PathVariable long vehicleId, @RequestBody TyreDto tyreDto) {
    return tyreService.saveNewTyre(vehicleId, tyreDto);
  }

  @PutMapping("/{tyreId}")
  @CacheEvict(value = "vehicleStatistics", allEntries = true)
  public TyreDto updateTyre(
      @PathVariable long vehicleId, @PathVariable long tyreId, @RequestBody TyreDto tyreDto) {
    return tyreService.updateTyre(vehicleId, tyreId, tyreDto);
  }

  /*@PatchMapping("/{tyreId}")
  public TyreDto updateTyreDistanceDriven(
      @PathVariable long vehicleId, @PathVariable long tyreId, @RequestParam int distanceDriven)
      throws ResourceNotFoundException {
    return tyreService.updateTyreDistanceDriven(vehicleId, tyreId, distanceDriven);
  }*/
}
