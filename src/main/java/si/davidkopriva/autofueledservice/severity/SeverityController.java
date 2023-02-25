package si.davidkopriva.autofueledservice.severity;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import si.davidkopriva.autofueledservice.severity.entity.SeverityDto;
import si.davidkopriva.autofueledservice.severity.entity.SeverityEntity;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/vehicle/{vehicleId}/severity")
public class SeverityController {

  private final SeverityRepository severityRepository;

  @Autowired
  public SeverityController(SeverityRepository severityRepository) {
    this.severityRepository = severityRepository;
  }

  @GetMapping()
  public List<SeverityDto> getAllSeverities(@PathVariable long vehicleId) {
    List<SeverityEntity> severityEntities = severityRepository.findByVehicleIdOrderByMax(vehicleId);
    if (!severityEntities.isEmpty()) {
      return severityEntities.stream().map(SeverityDto::new).toList();
    } else {
      return Collections.emptyList();
    }
  }

  @PostMapping()
  public ResponseEntity<SeverityDto> saveNewSeverity(
      @PathVariable long vehicleId, @RequestBody SeverityDto severityDto) {
    severityDto.setVehicleId(vehicleId);
    SeverityEntity severityEntity = new SeverityEntity(severityDto);
    SeverityEntity saved = severityRepository.save(severityEntity);

    return ResponseEntity.ok(new SeverityDto(saved));
  }

  @PutMapping("/{severityId}")
  public ResponseEntity<SeverityDto> updateSeverity(
      @PathVariable long vehicleId,
      @PathVariable long severityId,
      @RequestBody SeverityDto severityDto) {
    // no check if vehicle or stop actually exists. YOLO
    severityDto.setVehicleId(vehicleId);
    severityDto.setId(severityId);
    SeverityEntity severityEntity = new SeverityEntity(severityDto);
    SeverityEntity saved = severityRepository.save(severityEntity);

    return ResponseEntity.status(HttpStatus.CREATED).body(new SeverityDto(saved));
  }

  @DeleteMapping("/{severityId}")
  public ResponseEntity<SeverityDto> deleteSeverity(
      @PathVariable long vehicleId, @PathVariable long severityId) {
    SeverityEntity severityEntity = new SeverityEntity();
    severityEntity.setId(severityId);
    severityRepository.delete(severityEntity);

    return ResponseEntity.status(HttpStatus.ACCEPTED).build();
  }
}
