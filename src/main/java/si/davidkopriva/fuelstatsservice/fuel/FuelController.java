package si.davidkopriva.fuelstatsservice.fuel;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import si.davidkopriva.fuelstatsservice.exception.ResourceNotFoundException;
import si.davidkopriva.fuelstatsservice.fuel.entity.FuelDto;
import si.davidkopriva.fuelstatsservice.fuel.entity.FuelEntity;
import si.davidkopriva.fuelstatsservice.vehicles.VehicleRepository;
import si.davidkopriva.fuelstatsservice.vehicles.entity.VehicleEntity;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/vehicle/{vehicleId}/fuel")
@CrossOrigin(origins = "http://localhost:4200")
public class FuelController {

  private final FuelRepository fuelRepository;
  private final VehicleRepository vehicleRepository;

  @Autowired
  public FuelController(FuelRepository fuelRepository, VehicleRepository vehicleRepository) {
    this.fuelRepository = fuelRepository;
    this.vehicleRepository = vehicleRepository;
  }

  @GetMapping()
  public List<FuelDto> getAllFuels(@PathVariable long vehicleId) {
    List<FuelEntity> fuelEntities = fuelRepository.findByVehicleId(vehicleId);
    if (!fuelEntities.isEmpty()) {
      return fuelEntities.stream().map(FuelDto::new).toList();
    } else {
      return Collections.emptyList();
    }
  }

  @GetMapping("/latest")
  public ResponseEntity<FuelDto> getLatestFuel(@PathVariable long vehicleId)
      throws ResourceNotFoundException {
    FuelEntity fuel =
        fuelRepository
            .findTopFuelEntityByVehicleIdOrderByEndKilometresDesc(vehicleId)
            .orElseThrow(() -> new ResourceNotFoundException("Fuel not found"));
    return ResponseEntity.ok(new FuelDto(fuel));
  }

  @PostMapping()
  public FuelEntity saveNewFuel(@PathVariable long vehicleId, @RequestBody FuelDto fuelDto)
      throws ResourceNotFoundException {
    Optional<VehicleEntity> vehicle = vehicleRepository.findById(vehicleId);
    if (vehicle.isEmpty()) {
      throw new ResourceNotFoundException("Vehicle not found");
    }
    FuelEntity fuelEntity = fuelDto.convertToFuelEntity();
    fuelEntity.setVehicle(vehicle.get());
    return fuelRepository.save(fuelEntity);
  }
}
