package si.davidkopriva.autofueledservice.consumption;

import java.util.Collections;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import si.davidkopriva.autofueledservice.consumption.entity.*;
import si.davidkopriva.autofueledservice.exception.ResourceNotFoundException;

@RestController
@RequestMapping("/api/vehicle/{vehicleId}/consumption")
public class ConsumptionController {

  private final AdvancedConsumptionService advancedConsumptionService;

  @Autowired
  public ConsumptionController(
      @Qualifier("advancedConsumption") AdvancedConsumptionService advancedConsumptionService) {
    this.advancedConsumptionService = advancedConsumptionService;
  }

  @GetMapping()
  public ConsumptionBasicResponseDto getAllConsumptions(
      @PathVariable long vehicleId,
      @RequestParam SortDirection sortDirection,
      @RequestParam(required = false) Integer page,
      @RequestParam(defaultValue = "15", required = false) int pageSize) {

    List<ConsumptionEntity> consumptionEntities;
    int allCount;

    if (page != null) {
      Sort sort = Sort.by("date");
      if (sortDirection == SortDirection.ASCENDING) {
        sort = sort.ascending();
      } else {
        sort = sort.descending();
      }
      Pageable pageable = PageRequest.of(page, pageSize, sort);
      consumptionEntities =
          advancedConsumptionService.getAllConsumptionsWithPageable(vehicleId, pageable);
      allCount = advancedConsumptionService.countAllConsumptions(vehicleId);
    } else {
      consumptionEntities = advancedConsumptionService.getAllConsumptionsDateDesc(vehicleId);
      allCount = consumptionEntities.size();
      page = 0;
      pageSize = allCount;
    }

    if (!consumptionEntities.isEmpty()) {
      return new ConsumptionBasicResponseDto(
          consumptionEntities.stream().map(ConsumptionBasicDto::new).toList(),
          page,
          pageSize,
          allCount);
    } else {
      return new ConsumptionBasicResponseDto(Collections.emptyList(), page, pageSize, allCount);
    }
  }

  @GetMapping("/barebone")
  public List<ConsumptionBareBoneDto> getBareBoneConsumptions(@PathVariable long vehicleId) {
    List<ConsumptionEntity> consumptionEntities =
        advancedConsumptionService.getAllConsumptionsDateDesc(vehicleId);
    Collections.reverse(consumptionEntities);
    return consumptionEntities.stream().map(ConsumptionBareBoneDto::new).toList();
  }

  @GetMapping("/{consumptionId}")
  public ResponseEntity<ConsumptionDto> getConsumption(
      @PathVariable long vehicleId, @PathVariable long consumptionId)
      throws ResourceNotFoundException {
    ConsumptionEntity consumptionEntity = advancedConsumptionService.getConsumption(consumptionId);

    return ResponseEntity.ok(new ConsumptionDto(consumptionEntity));
  }

  @GetMapping("/latest")
  public ResponseEntity<ConsumptionDto> getLatestConsumption(@PathVariable long vehicleId)
      throws ResourceNotFoundException {
    ConsumptionEntity consumption = advancedConsumptionService.getLatestConsumption(vehicleId);
    return ResponseEntity.ok(new ConsumptionDto(consumption));
  }

  @GetMapping("/statistics")
  public ResponseEntity<ConsumptionStatisticsDto> getConsumptionStatistics(
      @PathVariable long vehicleId) throws ResourceNotFoundException {

    ConsumptionStatisticsDto statisticsDto = advancedConsumptionService.getStatistics(vehicleId);

    return ResponseEntity.ok(statisticsDto);
  }

  @PostMapping()
  @CacheEvict(
      value = {"allVehicles", "allBasicVehicles", "vehicle", "allTrips"},
      allEntries = true)
  public ResponseEntity<ConsumptionDto> saveNewConsumption(
      @PathVariable long vehicleId, @RequestBody ConsumptionAndStopDto consumptionAndStopDto) {

    ConsumptionEntity consumptionEntity =
        advancedConsumptionService.createNew(vehicleId, consumptionAndStopDto);

    return ResponseEntity.status(HttpStatus.CREATED).body(new ConsumptionDto(consumptionEntity));
  }

  @PutMapping("/{consumptionId}")
  @CacheEvict(
      value = {"allVehicles", "allBasicVehicles", "vehicle", "allTrips"},
      allEntries = true)
  public ResponseEntity<ConsumptionDto> updateConsumption(
      @PathVariable long vehicleId,
      @PathVariable long consumptionId,
      @RequestBody ConsumptionDto consumptionDto) {
    // no check if vehicle or stop actually exists. YOLO
    consumptionDto.setVehicleId(vehicleId);
    consumptionDto.setId(consumptionId);
    ConsumptionEntity saved = advancedConsumptionService.updateConsumption(consumptionDto);

    return ResponseEntity.status(HttpStatus.CREATED).body(new ConsumptionDto(saved));
  }

  @DeleteMapping("/{consumptionId}")
  public ResponseEntity<Object> deleteConsumption(
      @PathVariable long vehicleId, @PathVariable long consumptionId)
      throws ResourceNotFoundException {
    advancedConsumptionService.deleteConsumption(consumptionId);
    return ResponseEntity.status(HttpStatus.ACCEPTED).build();
  }
}
