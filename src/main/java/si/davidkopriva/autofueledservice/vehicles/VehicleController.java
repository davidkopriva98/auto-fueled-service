package si.davidkopriva.autofueledservice.vehicles;

import static si.davidkopriva.autofueledservice.helper.EntityImage.replaceImage;
import static si.davidkopriva.autofueledservice.helper.EntityImage.uploadImage;

import jakarta.transaction.Transactional;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import org.apache.tika.mime.MimeTypeException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import si.davidkopriva.autofueledservice.exception.ResourceNotFoundException;
import si.davidkopriva.autofueledservice.minio.MinioService;
import si.davidkopriva.autofueledservice.minio.entity.MinioItemNameDto;
import si.davidkopriva.autofueledservice.routes.entity.RouteDto;
import si.davidkopriva.autofueledservice.vehicles.entity.VehicleArchivedDto;
import si.davidkopriva.autofueledservice.vehicles.entity.VehicleBasicDto;
import si.davidkopriva.autofueledservice.vehicles.entity.VehicleDto;
import si.davidkopriva.autofueledservice.vehicles.entity.VehicleEntity;

@RestController
@RequestMapping("/api/vehicle")
public class VehicleController {

  private final VehicleRepository vehicleRepository;
  private final MinioService minioService;

  @Autowired
  public VehicleController(VehicleRepository vehicleRepository, MinioService minioService) {
    this.vehicleRepository = vehicleRepository;
    this.minioService = minioService;
  }

  @GetMapping()
  @Cacheable(value = "allVehicles")
  public ResponseEntity<List<VehicleDto>> getAllVehicles() {

    List<VehicleEntity> vehicleEntities = vehicleRepository.findAll(Sort.by("make", "model"));

    List<VehicleDto> vehicleDtos = vehicleEntities.stream().map(VehicleDto::new).toList();

    return ResponseEntity.ok(vehicleDtos);
  }

  @GetMapping("/basic")
  @Cacheable(value = "allBasicVehicles")
  public ResponseEntity<List<VehicleBasicDto>> getAllBasicVehicles() {
    List<VehicleEntity> vehicleEntities = vehicleRepository.findByArchivedFalse(Sort.by("make", "model"));
    List<VehicleBasicDto> vehicleDtos = new ArrayList<>();
    if (!vehicleEntities.isEmpty()) {
      vehicleDtos.addAll(vehicleEntities.stream().map(VehicleBasicDto::new).toList());
    }
    return ResponseEntity.ok(vehicleDtos);
  }

  @PatchMapping("/{id}/archived")
  @CacheEvict(
      value = {"allVehicles", "allBasicVehicles", "vehicle"},
      allEntries = true)
  public ResponseEntity<VehicleDto> patchVehicleArchived(
      @PathVariable Long id, @RequestBody VehicleArchivedDto archivedDto)
      throws ResourceNotFoundException {
    VehicleEntity vehicle = vehicleRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

    vehicle.setArchived(archivedDto.isArchived());
    VehicleEntity updated = vehicleRepository.save(vehicle);

    return ResponseEntity.ok(new VehicleDto(updated));
  }

  @GetMapping("/{vehicleId}/linked-routes")
  public ResponseEntity<List<RouteDto>> getAllVehicleLinkedRoutes(@PathVariable long vehicleId)
      throws ResourceNotFoundException {
    Optional<VehicleEntity> vehicle = vehicleRepository.findById(vehicleId);
    if (vehicle.isPresent()) {
      List<RouteDto> routeDtos = vehicle.get().getSavedRoutes().stream().map(RouteDto::new).toList();
      return ResponseEntity.ok(routeDtos);
    } else {
      throw new ResourceNotFoundException("Vehicle not found");
    }
  }

  @GetMapping("/{id}")
  @Cacheable(value = "vehicle", key = "#id + ',' + #includeImage")
  public ResponseEntity<VehicleDto> getVehicle(
      @PathVariable Long id, @RequestParam(defaultValue = "false") Boolean includeImage)
      throws ResourceNotFoundException {
    VehicleEntity vehicle =
        vehicleRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

    VehicleDto vehicleDto = new VehicleDto(vehicle);

    return ResponseEntity.ok().body(vehicleDto);
  }

  @PostMapping()
  @CacheEvict(
      value = {"allVehicles", "allBasicVehicles"},
      allEntries = true)
  public ResponseEntity<VehicleDto> saveNewVehicle(@RequestBody VehicleDto vehicle)
      throws IOException, MimeTypeException {
    VehicleEntity vehicleEntity = vehicleRepository.save(new VehicleEntity(vehicle));

    uploadImage(minioService, "vehicle", vehicle.getNewImage(), vehicleEntity.getId());

    return ResponseEntity.ok(new VehicleDto(vehicleEntity));
  }

  @PutMapping("/{id}")
  @CacheEvict(
      value = {"allVehicles", "allBasicVehicles", "vehicle"},
      allEntries = true)
  @Transactional
  public ResponseEntity<VehicleDto> updateVehicle(
      @RequestBody VehicleDto newVehicle, @PathVariable Long id)
      throws IOException, MimeTypeException {

    VehicleEntity existingVehicle = vehicleRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehicle not found"));

    existingVehicle.setMake(newVehicle.getMake());
    existingVehicle.setModel(newVehicle.getModel());
    existingVehicle.setFuelType(newVehicle.getFuelType());

    if (newVehicle.isReplaceImage()) {
      existingVehicle.setImageModifiedAt(OffsetDateTime.now());
      replaceImage(minioService, "vehicle", newVehicle.getNewImage(), id);
    }

    VehicleEntity updated = vehicleRepository.save(existingVehicle);

    return ResponseEntity.ok().body(new VehicleDto(updated));
  }
}
