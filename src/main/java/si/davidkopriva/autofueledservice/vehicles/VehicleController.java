package si.davidkopriva.autofueledservice.vehicles;

import static si.davidkopriva.autofueledservice.helper.Converters.convertBase64ToFile;
import static si.davidkopriva.autofueledservice.helper.Converters.convertInputStreamToBase64;
import static si.davidkopriva.autofueledservice.helper.EntityImage.replaceImage;
import static si.davidkopriva.autofueledservice.helper.EntityImage.uploadImage;
import static si.davidkopriva.autofueledservice.helper.MimeDetector.detectMime;
import static si.davidkopriva.autofueledservice.helper.MimeDetector.getExtensionType;
import static si.davidkopriva.autofueledservice.minio.MinioService.IMAGE_FILE_NAME;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.apache.tika.mime.MimeTypeException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import si.davidkopriva.autofueledservice.exception.ResourceNotFoundException;
import si.davidkopriva.autofueledservice.minio.MinioService;
import si.davidkopriva.autofueledservice.minio.entity.MinioItemNameDto;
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
  public ResponseEntity<List<VehicleDto>> getAllVehicles() {
    List<VehicleEntity> vehicleEntities = vehicleRepository.findAll(Sort.by("make", "model"));
    List<VehicleDto> vehicleDtos = new ArrayList<>();

    List<MinioItemNameDto> images = minioService.getDirFiles("vehicle");

    vehicleEntities.forEach(
        vehicleEntity -> {
          VehicleDto vehicleDto = new VehicleDto(vehicleEntity);

          Optional<String> correctFileName =
              images.stream()
                  .map(MinioItemNameDto::name)
                  .filter(
                      fileName ->
                          fileName.startsWith(
                              "vehicle/" + vehicleDto.getId() + "/" + IMAGE_FILE_NAME))
                  .findFirst();
          if (correctFileName.isPresent()) {
            try (InputStream stream = minioService.downloadFile(correctFileName.get())) {
              if (stream != null) {
                BufferedInputStream buffStream = new BufferedInputStream(stream);
                vehicleDto.setImage(
                    "data:"
                        + detectMime(buffStream)
                        + ";base64,"
                        + convertInputStreamToBase64(buffStream));
              }
            } catch (IOException e) {
              throw new RuntimeException(e);
            }
          }
          vehicleDtos.add(vehicleDto);
        });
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
  public ResponseEntity<VehicleDto> getVehicle(
      @PathVariable Long id, @RequestParam(defaultValue = "false") Boolean includeImage)
      throws ResourceNotFoundException {
    VehicleEntity vehicle =
        vehicleRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

    VehicleDto vehicleDto = new VehicleDto(vehicle);

    if (includeImage) {
      try (InputStream stream =
          minioService.downloadFile("vehicle/" + id + "/" + IMAGE_FILE_NAME)) {
        if (stream != null) {
          BufferedInputStream buffStream = new BufferedInputStream(stream);
          vehicleDto.setImage(
              "data:"
                  + detectMime(buffStream)
                  + ";base64,"
                  + convertInputStreamToBase64(buffStream));
        }
      } catch (IOException ignored) {
      }
    }

    return ResponseEntity.ok().body(vehicleDto);
  }

  @PostMapping()
  public ResponseEntity<VehicleDto> saveNewVehicle(@RequestBody VehicleDto vehicle)
      throws IOException, MimeTypeException {
    VehicleEntity vehicleEntity = vehicleRepository.save(new VehicleEntity(vehicle));

    uploadImage(minioService, "vehicle", vehicle.getNewImage(), vehicleEntity.getId());

    return ResponseEntity.ok(new VehicleDto(vehicleEntity));
  }

  @PutMapping("/{id}")
  private ResponseEntity<VehicleDto> updateVehicle(
      @RequestBody VehicleDto newVehicle, @PathVariable Long id)
      throws IOException, MimeTypeException {
    VehicleEntity vehicleEntity = new VehicleEntity(newVehicle);
    vehicleEntity.setId(id);
    VehicleEntity updated = vehicleRepository.save(vehicleEntity);

    if (newVehicle.isReplaceImage()) {
      replaceImage(minioService, "vehicle", newVehicle.getNewImage(), id);
    }

    return ResponseEntity.ok().body(new VehicleDto(updated));
  }

  /** Moves vehicle image from DB to Minio. */
  @PostMapping("/fix")
  private ResponseEntity<Long> fixVehicleImageLocations() {
    List<VehicleEntity> vehicles = vehicleRepository.findByImageIsNotNull();

    if (vehicles.isEmpty()) {
      return ResponseEntity.noContent().build();
    }

    vehicles.forEach(
        vehicle -> {
          String vehicleImage = vehicle.getImage();
          if (vehicleImage != null) {
            String contentType = vehicleImage.split(";")[0].split(":")[1];
            String base64String = vehicleImage.split(";")[1].split(",")[1];
            try {
              File file = convertBase64ToFile(base64String);
              minioService.uploadFile(
                  new FileInputStream(file),
                  file.length(),
                  contentType,
                  IMAGE_FILE_NAME + getExtensionType(contentType),
                  "vehicle/" + vehicle.getId());
            } catch (IOException | MimeTypeException e) {
              System.out.println("An error occurred: " + e.getMessage());
            }
          }
        });
    return ResponseEntity.accepted().build();
  }
}
