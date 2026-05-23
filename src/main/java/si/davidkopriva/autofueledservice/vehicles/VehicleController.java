package si.davidkopriva.autofueledservice.vehicles;

import static si.davidkopriva.autofueledservice.helper.EntityImage.replaceImage;
import static si.davidkopriva.autofueledservice.helper.EntityImage.uploadImage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import org.apache.tika.mime.MimeTypeException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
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
    CompletableFuture<List<VehicleEntity>> vehiclesFuture = CompletableFuture.supplyAsync(() ->
        vehicleRepository.findAll(Sort.by("make", "model")));

    CompletableFuture<List<MinioItemNameDto>> imagesFuture = CompletableFuture.supplyAsync(() ->
        minioService.getDirFiles("vehicle"));

    CompletableFuture.allOf(vehiclesFuture, imagesFuture).join();

    List<VehicleEntity> vehicleEntities = vehiclesFuture.join();
    List<MinioItemNameDto> images = imagesFuture.join();

    List<VehicleDto> vehicleDtos = new ArrayList<>();

    vehicleEntities.forEach(
        vehicleEntity -> {
          VehicleDto vehicleDto = new VehicleDto(vehicleEntity);
          images.stream()
              .filter(img -> img.name().contains("/" + vehicleEntity.getId() + "/"))
              .findFirst()
              .ifPresent(vehicleDto::setImage);
          vehicleDtos.add(vehicleDto);
        });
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

    if (includeImage) {
      List<MinioItemNameDto> images = minioService.getDirFiles("vehicle/" + id + "/");
      if (!images.isEmpty()) {
        vehicleDto.setImage(images.get(0));
      }
    }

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
  public ResponseEntity<VehicleDto> updateVehicle(
      @RequestBody VehicleDto newVehicle, @PathVariable Long id)
      throws IOException, MimeTypeException {
    VehicleEntity vehicleEntity = new VehicleEntity(newVehicle);
    vehicleEntity.setId(id);

    Optional<VehicleEntity> existingVehicle = vehicleRepository.findById(id);
    existingVehicle.ifPresent(entity -> vehicleEntity.setSavedRoutes(entity.getSavedRoutes()));

    VehicleEntity updated = vehicleRepository.save(vehicleEntity);

    if (newVehicle.isReplaceImage()) {
      replaceImage(minioService, "vehicle", newVehicle.getNewImage(), id);
    }

    return ResponseEntity.ok().body(new VehicleDto(updated));
  }
}
