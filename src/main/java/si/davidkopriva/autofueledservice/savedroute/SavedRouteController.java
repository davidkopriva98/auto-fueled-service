package si.davidkopriva.autofueledservice.savedroute;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import si.davidkopriva.autofueledservice.savedroute.entity.SavedRouteDto;
import si.davidkopriva.autofueledservice.savedroute.entity.SavedRouteEntity;

@RestController
@RequestMapping("/api/saved-route")
public class SavedRouteController {

  private final SavedRouteRepository savedRouteRepository;

  @Autowired
  public SavedRouteController(SavedRouteRepository savedRouteRepository) {
    this.savedRouteRepository = savedRouteRepository;
  }

  @GetMapping("/{id}")
  @CacheEvict(value = "allSavedRoutes", allEntries = true)
  public ResponseEntity<SavedRouteDto> getSavedRoute(@PathVariable Long id) {
    Optional<SavedRouteEntity> response = savedRouteRepository.findById(id);

    return response
        .map(entity -> ResponseEntity.ok(new SavedRouteDto(entity)))
        .orElseGet(() -> ResponseEntity.notFound().build());
  }

  @GetMapping
  @Cacheable(value = "allSavedRoutes")
  public ResponseEntity<List<SavedRouteDto>> getAllSavedRoutes() {
    List<SavedRouteDto> savedRouteDtos =
        savedRouteRepository.findAll().stream().map(SavedRouteDto::new).toList();

    if (savedRouteDtos.isEmpty()) {
      return ResponseEntity.noContent().build();
    }
    return ResponseEntity.ok(savedRouteDtos);
  }

  @PostMapping
  @CacheEvict(value = "allSavedRoutes", allEntries = true)
  public ResponseEntity<SavedRouteDto> createSavedRoute(@RequestBody SavedRouteDto savedRouteDto) {
    SavedRouteEntity savedRouteEntity =
        savedRouteRepository.save(new SavedRouteEntity(savedRouteDto));
    return ResponseEntity.ok(new SavedRouteDto(savedRouteEntity));
  }

  @PutMapping("/{id}")
  @CacheEvict(value = "allSavedRoutes", allEntries = true)
  public ResponseEntity<SavedRouteDto> updateSavedRoute(
      @PathVariable Long id, @RequestBody SavedRouteDto savedRouteDto) {
    SavedRouteEntity updated = new SavedRouteEntity(savedRouteDto);
    updated.setId(id);
    SavedRouteEntity savedRouteEntity = savedRouteRepository.save(updated);
    return ResponseEntity.ok(new SavedRouteDto(savedRouteEntity));
  }

  @DeleteMapping("/{id}")
  @CacheEvict(value = "allSavedRoutes", allEntries = true)
  public ResponseEntity<Object> deleteSavedRoute(@PathVariable Long id) {
    savedRouteRepository.deleteById(id);
    return ResponseEntity.accepted().build();
  }
}
