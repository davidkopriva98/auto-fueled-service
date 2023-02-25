package si.davidkopriva.autofueledservice.vehicles;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import si.davidkopriva.autofueledservice.exception.ResourceNotFoundException;
import si.davidkopriva.autofueledservice.vehicles.entity.VehicleBasicDto;
import si.davidkopriva.autofueledservice.vehicles.entity.VehicleDto;
import si.davidkopriva.autofueledservice.vehicles.entity.VehicleEntity;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/vehicle")
public class VehicleController {

  private final VehicleRepository vehicleRepository;

  @Autowired
  public VehicleController(VehicleRepository vehicleRepository) {
    this.vehicleRepository = vehicleRepository;
  }

  @GetMapping()
  public ResponseEntity<List<VehicleDto>> getAllVehicles() {
    List<VehicleEntity> vehicleEntities = vehicleRepository.findAll(Sort.by("make", "model"));
    List<VehicleDto> vehicleDtos = new ArrayList<>();
    if (!vehicleEntities.isEmpty()) {
      vehicleDtos.addAll(vehicleEntities.stream().map(VehicleDto::new).toList());
    }
    return ResponseEntity.ok(vehicleDtos);
  }

  @GetMapping("/basic")
  public ResponseEntity<List<VehicleBasicDto>> getAllBasicVehicles() {
    List<VehicleEntity> vehicleEntities = vehicleRepository.findAll(Sort.by("make", "model"));
    List<VehicleBasicDto> vehicleDtos = new ArrayList<>();
    if (!vehicleEntities.isEmpty()) {
      vehicleDtos.addAll(vehicleEntities.stream().map(VehicleBasicDto::new).toList());
    }
    return ResponseEntity.ok(vehicleDtos);
  }

  @GetMapping("/{id}")
  public ResponseEntity<VehicleDto> getVehicle(@PathVariable Long id)
      throws ResourceNotFoundException {
    VehicleEntity vehicle =
        vehicleRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));
    return ResponseEntity.ok().body(new VehicleDto(vehicle));
  }

  @PostMapping()
  public ResponseEntity<VehicleDto> saveNewVehicle(@RequestBody VehicleDto vehicle) {
    VehicleEntity vehicleEntity = vehicleRepository.save(new VehicleEntity(vehicle));
    System.out.println(vehicleEntity.getCreatedAt());
    System.out.println(vehicleEntity.getId());
    return ResponseEntity.ok(new VehicleDto(vehicleEntity));
  }

  @PutMapping("/{id}")
  private ResponseEntity<VehicleDto> updateVehicle(
      @RequestBody VehicleDto newVehicle, @PathVariable Long id) {
    VehicleEntity vehicleEntity = new VehicleEntity(newVehicle);
    vehicleEntity.setId(id);
    VehicleEntity updated = vehicleRepository.save(vehicleEntity);

    return ResponseEntity.ok().body(new VehicleDto(updated));
  }
}
