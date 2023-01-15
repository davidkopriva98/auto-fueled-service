package si.davidkopriva.fuelstatsservice.vehicles;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/vehicle")
public class VehicleController {
  private final VehicleRepository vehicleRepository;

  @Autowired
  public VehicleController(VehicleRepository vehicleRepository) {
    this.vehicleRepository = vehicleRepository;
  }

  @GetMapping("/")
  public List<VehicleEntity> getAllVehicles() {
    return vehicleRepository.findAll();
  }

  @GetMapping("/{id}")
  public VehicleEntity getVehicle(@PathVariable Long id) {
    return vehicleRepository.findById(id).orElseThrow();
  }
}
