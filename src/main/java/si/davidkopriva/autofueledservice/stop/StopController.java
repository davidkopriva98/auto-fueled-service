package si.davidkopriva.autofueledservice.stop;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import si.davidkopriva.autofueledservice.consumption.entity.ConsumptionAndStopDto;
import si.davidkopriva.autofueledservice.exception.ResourceNotFoundException;
import si.davidkopriva.autofueledservice.stop.entity.StopDto;
import si.davidkopriva.autofueledservice.stop.entity.StopEntity;

import java.util.List;

@RestController
@RequestMapping("/api/vehicle/{vehicleId}/stop")
public class StopController {

    private final AdvancedStopService advancedStopService;

    @Autowired
    public StopController(@Qualifier("advancedStop") AdvancedStopService advancedStopService) {
        this.advancedStopService = advancedStopService;
    }

    @GetMapping("/{stopId}")
    public ResponseEntity<StopDto> getStopEntity(
            @PathVariable long vehicleId, @PathVariable long stopId) throws ResourceNotFoundException {
        return ResponseEntity.ok(advancedStopService.getStop(stopId));
    }

    @GetMapping("/dangling")
    public ResponseEntity<List<StopDto>> getDanglingStops(@PathVariable long vehicleId) {
        return ResponseEntity.ok(advancedStopService.getDanglingStops(vehicleId));
    }

    @GetMapping("/all")
    public ResponseEntity<List<StopDto>> getAllStops(@PathVariable long vehicleId) {
        return ResponseEntity.ok(advancedStopService.getAllVehicleStops(vehicleId));
    }

    @PostMapping()
    @CacheEvict(value = "vehicleStatistics", allEntries = true)
    public ResponseEntity<StopDto> createStopEntity(
            @PathVariable long vehicleId, @RequestBody StopDto stopDto) {
        // no check if vehicle actually exists. YOLO
        StopEntity newlyCreatedStop = advancedStopService.createNewStop(vehicleId, stopDto);

        return ResponseEntity.status(HttpStatus.CREATED).body(new StopDto(newlyCreatedStop));
    }

    @PutMapping("/{stopId}")
    @CacheEvict(value = "vehicleStatistics", allEntries = true)
    public ResponseEntity<StopDto> updateStopEntity(
            @PathVariable long vehicleId, @PathVariable long stopId, @RequestBody StopDto stopDto) {
        // no check if vehicle or stop actually exists. YOLO
        StopEntity newlyCreatedStop = advancedStopService.updateStop(vehicleId, stopId, stopDto);

        return ResponseEntity.ok(new StopDto(newlyCreatedStop));
    }

    @PutMapping("/{stopId}/with-consumption/{consumptionId}")
    @CacheEvict(value = "vehicleStatistics", allEntries = true)
    public ResponseEntity<Object> updateStopAndConsumptionEntity(
            @PathVariable long vehicleId, @PathVariable long stopId, @PathVariable long consumptionId, @RequestBody ConsumptionAndStopDto consumptionAndStopDto) {
        // no check if vehicle or stop actually exists. YOLO
        StopEntity newlyCreatedStop = advancedStopService.updateStopAndConsumption(vehicleId, stopId, consumptionId, consumptionAndStopDto);

        return ResponseEntity.ok().build();
    }
}
