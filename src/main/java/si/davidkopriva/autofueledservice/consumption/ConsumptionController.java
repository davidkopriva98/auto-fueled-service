package si.davidkopriva.autofueledservice.consumption;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import si.davidkopriva.autofueledservice.consumption.entity.ConsumptionDto;
import si.davidkopriva.autofueledservice.consumption.entity.ConsumptionEntity;
import si.davidkopriva.autofueledservice.exception.ResourceNotFoundException;
import si.davidkopriva.autofueledservice.vehicles.VehicleRepository;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/vehicle/{vehicleId}/consumption")
@CrossOrigin(origins = "http://localhost:4200")
public class ConsumptionController {

  private final ConsumptionRepository consumptionRepository;
  private final VehicleRepository vehicleRepository;

  @Autowired
  public ConsumptionController(
      ConsumptionRepository consumptionRepository, VehicleRepository vehicleRepository) {
    this.consumptionRepository = consumptionRepository;
    this.vehicleRepository = vehicleRepository;
  }

  @GetMapping()
  public List<ConsumptionDto> getAllConsumptions(@PathVariable long vehicleId) {
    List<ConsumptionEntity> fuelEntities =
        consumptionRepository.findByVehicleIdOrderByDateDesc(vehicleId);
    if (!fuelEntities.isEmpty()) {
      return fuelEntities.stream().map(ConsumptionDto::new).toList();
    } else {
      return Collections.emptyList();
    }
  }

  @GetMapping("/{consumptionId}")
  public ResponseEntity<ConsumptionDto> getConsumption(
      @PathVariable long vehicleId, @PathVariable long consumptionId)
      throws ResourceNotFoundException {
    ConsumptionEntity consumptionEntity =
        consumptionRepository
            .findById(consumptionId)
            .orElseThrow(() -> new ResourceNotFoundException("Consumption not found"));
    ;

    return ResponseEntity.ok(new ConsumptionDto(consumptionEntity));
  }

  @GetMapping("/latest")
  public ResponseEntity<ConsumptionDto> getLatestConsumption(@PathVariable long vehicleId)
      throws ResourceNotFoundException {
    ConsumptionEntity fuel =
        consumptionRepository
            .findTopConsumptionEntityByVehicleIdOrderByEndKilometresDesc(vehicleId)
            .orElseThrow(() -> new ResourceNotFoundException("Consumption not found"));
    return ResponseEntity.ok(new ConsumptionDto(fuel));
  }

  @PostMapping()
  public ConsumptionEntity saveNewConsumption(
      @PathVariable long vehicleId, @RequestBody ConsumptionDto consumptionDto) {

    consumptionDto.setVehicleId(vehicleId);
    ConsumptionEntity consumptionEntity = new ConsumptionEntity(consumptionDto);
    return consumptionRepository.save(consumptionEntity);
  }
}
