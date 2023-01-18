package si.davidkopriva.fuelstatsservice.fuel;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import si.davidkopriva.fuelstatsservice.exception.ResourceNotFoundException;
import si.davidkopriva.fuelstatsservice.vehicles.VehicleEntity;
import si.davidkopriva.fuelstatsservice.vehicles.VehicleRepository;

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
  public List<FuelEntity> getAllFuels(@PathVariable long vehicleId) {
    return fuelRepository.findByVehicleId(vehicleId);
  }

  @PostMapping()
  public FuelEntity saveNewFuel(@PathVariable long vehicleId, @RequestBody FuelEntity fuel)
      throws ResourceNotFoundException {
    Optional<VehicleEntity> vehicle = vehicleRepository.findById(vehicleId);
    if (vehicle.isEmpty()) {
      throw new ResourceNotFoundException("Vehicle not found");
    }
    fuel.setVehicle(vehicle.get());
    return fuelRepository.save(fuel);
  }
}
