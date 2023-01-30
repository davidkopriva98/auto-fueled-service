package si.davidkopriva.fuelstatsservice.vehicles;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import si.davidkopriva.fuelstatsservice.exception.ResourceNotFoundException;
import si.davidkopriva.fuelstatsservice.vehicles.entity.VehicleEntity;

import java.util.List;

@RestController
@RequestMapping("/api/vehicle")
@CrossOrigin(origins = "['http://localhost:4200', 'http://localhost']")
public class VehicleController {
  private final VehicleRepository vehicleRepository;

  @Autowired
  public VehicleController(VehicleRepository vehicleRepository) {
    this.vehicleRepository = vehicleRepository;
  }

  @GetMapping()
  public List<VehicleEntity> getAllVehicles() {
    return vehicleRepository.findAll();
  }

  @GetMapping("/{id}")
  public ResponseEntity<VehicleEntity> getVehicle(@PathVariable Long id)
      throws ResourceNotFoundException {
    VehicleEntity vehicle =
        vehicleRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));
    return ResponseEntity.ok().body(vehicle);
  }

  @PostMapping()
  public VehicleEntity saveNewVehicle(@RequestBody VehicleEntity vehicle) {
    return vehicleRepository.save(vehicle);
  }

  @PutMapping("/{id}")
  private ResponseEntity<VehicleEntity> updateVehicle(
      @RequestBody VehicleEntity newVehicle, @PathVariable Long id)
      throws ResourceNotFoundException {
    VehicleEntity vehicleEntity =
        vehicleRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

    vehicleEntity.setMake(newVehicle.getMake());
    vehicleEntity.setModel(newVehicle.getModel());
    vehicleEntity.setImage(newVehicle.getImage());
    vehicleRepository.save(vehicleEntity);

    return ResponseEntity.ok().body(vehicleEntity);
  }
}
