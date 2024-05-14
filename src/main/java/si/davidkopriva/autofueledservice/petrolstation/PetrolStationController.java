package si.davidkopriva.autofueledservice.petrolstation;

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
import si.davidkopriva.autofueledservice.petrolstation.entity.PetrolStationBasicDto;
import si.davidkopriva.autofueledservice.petrolstation.entity.PetrolStationDto;
import si.davidkopriva.autofueledservice.petrolstation.entity.PetrolStationEntity;

@RestController
@RequestMapping("/api/petrol-station")
public class PetrolStationController {

  private final PetrolStationRepository petrolStationRepository;
  private final MinioService minioService;

  @Autowired
  public PetrolStationController(
      PetrolStationRepository petrolStationRepository, MinioService minioService) {
    this.petrolStationRepository = petrolStationRepository;
    this.minioService = minioService;
  }

  @GetMapping("/{petrolStationId}")
  public PetrolStationDto getPetrolStation(@PathVariable long petrolStationId)
      throws ResourceNotFoundException {
    PetrolStationEntity petrolStationEntity =
        petrolStationRepository
            .findById(petrolStationId)
            .orElseThrow(() -> new ResourceNotFoundException("Petrol station not found"));
    PetrolStationDto petrolStationDto = new PetrolStationDto(petrolStationEntity);
    List<MinioItemNameDto> image = minioService.getDirFiles("petrol-station/" + petrolStationId);
    if (!image.isEmpty()) {
      try (InputStream stream = minioService.downloadFile(image.get(0).name())) {
        if (stream != null) {
          BufferedInputStream buffStream = new BufferedInputStream(stream);
          petrolStationDto.setImage(
              "data:"
                  + detectMime(buffStream)
                  + ";base64,"
                  + convertInputStreamToBase64(buffStream));
        }
      } catch (IOException ignored) {
      }
    }
    return petrolStationDto;
  }

  @GetMapping
  public List<PetrolStationDto> getAllPetrolStations(
      @RequestParam(defaultValue = "true", required = false) String sortOnlyByBrand) {

    List<Sort.Order> orders = new ArrayList<>();

    if (sortOnlyByBrand.equalsIgnoreCase("false")) {
      Sort.Order StartTimeOrder = new Sort.Order(Sort.Direction.DESC, "lastUsed");
      orders.add(StartTimeOrder);
    }
    Sort.Order progDateOrder = new Sort.Order(Sort.Direction.ASC, "brand");
    orders.add(progDateOrder);

    List<MinioItemNameDto> images = minioService.getDirFiles("petrol-station");

    return petrolStationRepository.findAll(Sort.by(orders)).stream()
        .map(
            petrolStation -> {
              PetrolStationDto petrolStationDto = new PetrolStationDto(petrolStation);
              Optional<String> correctFileName =
                  images.stream()
                      .map(MinioItemNameDto::name)
                      .filter(
                          fileName ->
                              fileName.startsWith(
                                  "petrol-station/"
                                      + petrolStationDto.getId()
                                      + "/"
                                      + IMAGE_FILE_NAME))
                      .findFirst();
              if (correctFileName.isPresent()) {
                try (InputStream stream = minioService.downloadFile(correctFileName.get())) {
                  if (stream != null) {
                    BufferedInputStream buffStream = new BufferedInputStream(stream);
                    petrolStationDto.setImage(
                        "data:"
                            + detectMime(buffStream)
                            + ";base64,"
                            + convertInputStreamToBase64(buffStream));
                  }
                } catch (IOException ignored) {
                }
              }
              return petrolStationDto;
            })
        .toList();
  }

  @PostMapping()
  public PetrolStationBasicDto saveNewPetrolStation(@RequestBody PetrolStationDto petrolStationDto)
      throws IOException, MimeTypeException {
    PetrolStationEntity petrolStationEntity =
        petrolStationRepository.save(new PetrolStationEntity(petrolStationDto));

    uploadImage(
        minioService,
        "petrol-station",
        petrolStationDto.getNewImage(),
        petrolStationEntity.getId());

    return new PetrolStationBasicDto(petrolStationEntity);
  }

  @PutMapping("/{petrolStationId}")
  public PetrolStationBasicDto updatePetrolStation(
      @PathVariable long petrolStationId, @RequestBody PetrolStationDto petrolStationDto)
      throws IOException, MimeTypeException {
    PetrolStationEntity petrolStationEntity = new PetrolStationEntity(petrolStationDto);
    petrolStationEntity.setId(petrolStationId);

    PetrolStationEntity updated = petrolStationRepository.save(petrolStationEntity);

    if (petrolStationDto.isReplaceImage()) {
      replaceImage(minioService, "petrol-station", petrolStationDto.getNewImage(), petrolStationId);
    }

    return new PetrolStationBasicDto(updated);
  }

  @PostMapping("/fix")
  public ResponseEntity<Object> fixPetrolStationImageLocations() {
    List<PetrolStationEntity> ps = petrolStationRepository.findByImageIsNotNull();

    if (ps.isEmpty()) {
      return ResponseEntity.noContent().build();
    }

    ps.forEach(
        petrolStation -> {
          String petrolStationImage = petrolStation.getImage();
          if (petrolStationImage != null) {
            String contentType = petrolStationImage.split(";")[0].split(":")[1];
            String base64String = petrolStationImage.split(";")[1].split(",")[1];
            try {
              File file = convertBase64ToFile(base64String);
              minioService.uploadFile(
                  new FileInputStream(file),
                  file.length(),
                  contentType,
                  IMAGE_FILE_NAME + getExtensionType(contentType),
                  "petrol-station/" + petrolStation.getId());
            } catch (IOException | MimeTypeException e) {
              System.out.println("An error occurred: " + e.getMessage());
            }
          }
        });
    return ResponseEntity.accepted().build();
  }
}
