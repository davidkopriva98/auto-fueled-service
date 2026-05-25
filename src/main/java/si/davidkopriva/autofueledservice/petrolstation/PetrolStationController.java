package si.davidkopriva.autofueledservice.petrolstation;

import static si.davidkopriva.autofueledservice.helper.EntityImage.replaceImage;
import static si.davidkopriva.autofueledservice.helper.EntityImage.uploadImage;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import org.apache.tika.mime.MimeTypeException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Sort;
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
  @Cacheable(value = "petrolStation", key = "#petrolStationId")
  public PetrolStationDto getPetrolStation(@PathVariable long petrolStationId)
      throws ResourceNotFoundException {
    PetrolStationEntity petrolStationEntity =
        petrolStationRepository
            .findById(petrolStationId)
            .orElseThrow(() -> new ResourceNotFoundException("Petrol station not found"));

    return new PetrolStationDto(petrolStationEntity);
  }

  @GetMapping()
  @Cacheable(value = "allPetrolStations")
  public List<PetrolStationDto> getAllPetrolStations(
      @RequestParam(defaultValue = "true", required = false) String sortOnlyByBrand) {

    List<Sort.Order> orders = new ArrayList<>();

    if (sortOnlyByBrand.equalsIgnoreCase("false")) {
      Sort.Order StartTimeOrder = new Sort.Order(Sort.Direction.DESC, "lastUsed");
      orders.add(StartTimeOrder);
    }
    Sort.Order progDateOrder = new Sort.Order(Sort.Direction.ASC, "brand");
    orders.add(progDateOrder);

    return petrolStationRepository.findAll(Sort.by(orders)).stream()
        .map(
            PetrolStationDto::new)
        .toList();
  }

  @PostMapping()
  @CacheEvict(
      value = {"allPetrolStations"},
      allEntries = true)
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
  @CacheEvict(
      value = {"allPetrolStations", "petrolStation"},
      allEntries = true)
  public PetrolStationBasicDto updatePetrolStation(
      @PathVariable long petrolStationId, @RequestBody PetrolStationDto petrolStationDto)
      throws IOException, MimeTypeException, ResourceNotFoundException {

    PetrolStationEntity existingPetrolStation =
        petrolStationRepository
            .findById(petrolStationId)
            .orElseThrow(() -> new ResourceNotFoundException("Petrol station not found"));

    existingPetrolStation.setBrand(petrolStationDto.getBrand());

    if (petrolStationDto.isReplaceImage()) {
      existingPetrolStation.setImageModifiedAt(OffsetDateTime.now());
      replaceImage(minioService, "petrol-station", petrolStationDto.getNewImage(), petrolStationId);
    }

    PetrolStationEntity updated = petrolStationRepository.save(existingPetrolStation);

    return new PetrolStationBasicDto(updated);
  }
}
