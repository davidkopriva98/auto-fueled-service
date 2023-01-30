package si.davidkopriva.fuelstatsservice.petrolstation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;
import si.davidkopriva.fuelstatsservice.exception.ResourceNotFoundException;
import si.davidkopriva.fuelstatsservice.petrolstation.entity.PetrolStationBasicDto;
import si.davidkopriva.fuelstatsservice.petrolstation.entity.PetrolStationDto;
import si.davidkopriva.fuelstatsservice.petrolstation.entity.PetrolStationEntity;

import java.util.List;

@RestController
@RequestMapping("/api/petrol-station")
@CrossOrigin(origins = "['http://localhost:4200', 'http://localhost']")
public class PetrolStationController {

  private final PetrolStationRepository petrolStationRepository;

  @Autowired
  public PetrolStationController(PetrolStationRepository petrolStationRepository) {
    this.petrolStationRepository = petrolStationRepository;
  }

  @GetMapping("/{petrolStationId}")
  public PetrolStationDto getPetrolStation(@PathVariable long petrolStationId)
      throws ResourceNotFoundException {
    PetrolStationEntity petrolStationEntity =
        petrolStationRepository
            .findById(petrolStationId)
            .orElseThrow(() -> new ResourceNotFoundException("Petrol station not found"));
    return new PetrolStationDto(petrolStationEntity);
  }

  @GetMapping
  public List<PetrolStationDto> getAllPetrolStations() {
    return petrolStationRepository.findAll(Sort.by("brand")).stream()
        .map(PetrolStationDto::new)
        .toList();
  }

  @GetMapping("/basic")
  public List<PetrolStationBasicDto> getAllPetrolStationsBasic() {
    return petrolStationRepository.findAll().stream().map(PetrolStationBasicDto::new).toList();
  }

  @PostMapping()
  public PetrolStationBasicDto saveNewPetrolStation(
      @RequestBody PetrolStationDto petrolStationDto) {
    PetrolStationEntity petrolStationEntity =
        petrolStationRepository.save(new PetrolStationEntity(petrolStationDto));
    return new PetrolStationBasicDto(petrolStationEntity);
  }

  @PutMapping("/{petrolStationId}")
  public PetrolStationBasicDto updatePetrolStation(
      @PathVariable long petrolStationId, @RequestBody PetrolStationDto petrolStationDto) {
    PetrolStationEntity petrolStationEntity = new PetrolStationEntity(petrolStationDto);
    petrolStationEntity.setId(petrolStationId);

    PetrolStationEntity updated = petrolStationRepository.save(petrolStationEntity);
    return new PetrolStationBasicDto(updated);
  }
}
