package si.davidkopriva.autofueledservice.stop;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import si.davidkopriva.autofueledservice.consumption.entity.ConsumptionEntity;
import si.davidkopriva.autofueledservice.exception.ResourceNotFoundException;
import si.davidkopriva.autofueledservice.stop.entity.StopDto;
import si.davidkopriva.autofueledservice.stop.entity.StopEntity;
import si.davidkopriva.autofueledservice.stop.entity.UpdateStopsDto;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/vehicle/{vehicleId}/stop")
public class StopController {

  private final StopRepository stopRepository;

  @Autowired
  public StopController(StopRepository stopRepository) {
    this.stopRepository = stopRepository;
  }

  @GetMapping("/{stopId}")
  public ResponseEntity<StopDto> getStopEntity(
      @PathVariable long vehicleId, @PathVariable long stopId) throws ResourceNotFoundException {
    StopEntity stopEntity =
        stopRepository
            .findById(stopId)
            .orElseThrow(() -> new ResourceNotFoundException("Stop not found."));
    return ResponseEntity.ok(new StopDto(stopEntity));
  }

  @GetMapping("/dangling")
  public ResponseEntity<List<StopDto>> getDanglingStops(@PathVariable long vehicleId) {
    List<StopEntity> stops =
        stopRepository.findAllByVehicleIdAndPartOfConsumptionId(vehicleId, null);
    List<StopDto> stopDtos = new ArrayList<>();
    if (!stops.isEmpty()) {
      stopDtos.addAll(stops.stream().map(StopDto::new).toList());
    }
    return ResponseEntity.ok(stopDtos);
  }

  @GetMapping("/all")
  public ResponseEntity<List<StopDto>> getAllStops(@PathVariable long vehicleId) {
    List<StopEntity> stops = stopRepository.findAllByVehicleId(vehicleId);
    List<StopDto> stopDtos = new ArrayList<>();
    if (!stops.isEmpty()) {
      stopDtos.addAll(stops.stream().map(StopDto::new).toList());
    }
    return ResponseEntity.ok(stopDtos);
  }

  @PostMapping()
  public ResponseEntity<StopDto> createStopEntity(
      @PathVariable long vehicleId, @RequestBody StopDto stopDto) {
    // no check if vehicle actually exists. YOLO
    stopDto.setVehicleId(vehicleId);
    StopEntity stopEntity = new StopEntity(stopDto);
    StopEntity newlyCreatedStop = stopRepository.save(stopEntity);
    return ResponseEntity.status(HttpStatus.CREATED).body(new StopDto(newlyCreatedStop));
  }

  @PutMapping("/{stopId}")
  public ResponseEntity<StopDto> updateStopEntity(
      @PathVariable long vehicleId, @PathVariable long stopId, @RequestBody StopDto stopDto) {
    // no check if vehicle or stop actually exists. YOLO
    stopDto.setVehicleId(vehicleId);
    stopDto.setId(stopId);
    StopEntity stopEntity = new StopEntity(stopDto);
    StopEntity newlyCreatedStop = stopRepository.save(stopEntity);
    return ResponseEntity.status(HttpStatus.CREATED).body(new StopDto(newlyCreatedStop));
  }

  @PutMapping("/connect/consumption/{consumptionId}")
  public ResponseEntity<Integer> updateMultipleStopEntities(
      @PathVariable long vehicleId,
      @PathVariable long consumptionId,
      @RequestBody UpdateStopsDto updateStopsDto) {

    ConsumptionEntity consumptionEntity = new ConsumptionEntity();
    consumptionEntity.setId(consumptionId);

    List<StopEntity> updatedStops = new ArrayList<>();
    updateStopsDto
        .getStopIds()
        .forEach(
            stopId -> {
              Optional<StopEntity> stop = stopRepository.findById(stopId);
              if (stop.isPresent()) {
                stop.get().setPartOfConsumption(consumptionEntity);
                updatedStops.add(stop.get());
              }
            });
    stopRepository.saveAll(updatedStops);
    return ResponseEntity.ok(updatedStops.size());
  }
}
