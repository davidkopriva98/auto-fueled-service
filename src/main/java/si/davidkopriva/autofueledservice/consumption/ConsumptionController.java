package si.davidkopriva.autofueledservice.consumption;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import si.davidkopriva.autofueledservice.consumption.entity.*;
import si.davidkopriva.autofueledservice.exception.ResourceNotFoundException;
import si.davidkopriva.autofueledservice.stop.entity.StopEntity;
import si.davidkopriva.autofueledservice.vehicles.VehicleRepository;

import java.util.Collections;
import java.util.List;
import java.util.OptionalDouble;

@RestController
@RequestMapping("/api/vehicle/{vehicleId}/consumption")
public class ConsumptionController {

    private final ConsumptionRepository consumptionRepository;
    private final VehicleRepository vehicleRepository;

    @Autowired
    public ConsumptionController(
            ConsumptionRepository consumptionRepository, VehicleRepository vehicleRepository) {
        this.consumptionRepository = consumptionRepository;
        this.vehicleRepository = vehicleRepository;
    }

    @GetMapping()
    public ConsumptionBasicResponseDto getAllConsumptions(
            @PathVariable long vehicleId, @RequestParam SortDirection sortDirection,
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
            consumptionEntities = consumptionRepository.findByVehicleId(vehicleId, pageable);
            allCount = consumptionRepository.countAllByVehicleId(vehicleId);
        } else {
            consumptionEntities = consumptionRepository.findByVehicleIdOrderByDateDesc(vehicleId);
            allCount = consumptionEntities.size();
            page = 0;
            pageSize = allCount;
        }

        if (!consumptionEntities.isEmpty()) {
            return new ConsumptionBasicResponseDto(consumptionEntities.stream().map(ConsumptionBasicDto::new).toList(), page, pageSize, allCount);
        } else {
            return new ConsumptionBasicResponseDto(Collections.emptyList(), page, pageSize, allCount);
        }
    }

    @GetMapping("/barebone")
    public List<ConsumptionBareBoneDto> getBareBoneConsumptions(@PathVariable long vehicleId) {
        List<ConsumptionEntity> consumptionEntities = consumptionRepository.findByVehicleIdOrderByDateDesc(vehicleId);
        Collections.reverse(consumptionEntities);
        return consumptionEntities.stream().map(ConsumptionBareBoneDto::new).toList();
    }

    @GetMapping("/{consumptionId}")
    public ResponseEntity<ConsumptionDto> getConsumption(
            @PathVariable long vehicleId, @PathVariable long consumptionId)
            throws ResourceNotFoundException {
        ConsumptionEntity consumptionEntity =
                consumptionRepository
                        .findById(consumptionId)
                        .orElseThrow(() -> new ResourceNotFoundException("Consumption not found"));

        return ResponseEntity.ok(new ConsumptionDto(consumptionEntity));
    }

    @GetMapping("/latest")
    public ResponseEntity<ConsumptionDto> getLatestConsumption(@PathVariable long vehicleId)
            throws ResourceNotFoundException {
        ConsumptionEntity consumption =
                consumptionRepository
                        .findTopConsumptionEntityByVehicleIdOrderByEndKilometresDesc(vehicleId)
                        .orElseThrow(() -> new ResourceNotFoundException("Consumption not found"));
        return ResponseEntity.ok(new ConsumptionDto(consumption));
    }

    @GetMapping("/statistics")
    public ResponseEntity<ConsumptionStatisticsDto> getConsumptionStatistics(
            @PathVariable long vehicleId) throws ResourceNotFoundException {

        List<ConsumptionEntity> consumptionEntities =
                consumptionRepository.findByVehicleIdOrderByConsumptionDesc(vehicleId).stream()
                        .filter(consumption -> !consumption.isFirstFuel())
                        .toList();
        if (consumptionEntities.isEmpty()) {
            throw new ResourceNotFoundException("Consumptions not found");
        } else {
            consumptionEntities =
                    consumptionEntities.stream()
                            .filter(consumptionEntity -> consumptionEntity.getConsumption() != null)
                            .toList();

            OptionalDouble medianConsumption;
            if (consumptionEntities.size() % 2 == 0) {
                medianConsumption = consumptionEntities.stream().skip(consumptionEntities.size() / 2 - 1).limit(2).mapToDouble(ConsumptionEntity::getConsumption).average();
            } else {
                medianConsumption = consumptionEntities.stream().skip(consumptionEntities.size() / 2).limit(1).mapToDouble(ConsumptionEntity::getConsumption).average();
            }

            double sumLitres = consumptionEntities.stream().mapToDouble(consumptionEntity -> consumptionEntity.getStopEntities().stream().mapToDouble(StopEntity::getLitres).sum()).sum();
            double sumTrips = consumptionEntities.stream().mapToDouble(ConsumptionEntity::getTripKilometres).sum();


            ConsumptionStatisticsDto statisticsDto = new ConsumptionStatisticsDto();
            if (medianConsumption.isPresent()) {
                statisticsDto.setMedian(medianConsumption.getAsDouble());
            }
            statisticsDto.setAverage(sumLitres * 100 / sumTrips);
            statisticsDto.setMax(consumptionEntities.get(0).getConsumption());
            statisticsDto.setMaxId(consumptionEntities.get(0).getId());
            statisticsDto.setMin(
                    consumptionEntities.get(consumptionEntities.size() - 1).getConsumption());
            statisticsDto.setMinId(consumptionEntities.get(consumptionEntities.size() - 1).getId());
            statisticsDto.setNumOfStops(consumptionEntities.size());

            return ResponseEntity.ok(statisticsDto);
        }
    }

    @PostMapping()
    public ResponseEntity<ConsumptionDto> saveNewConsumption(
            @PathVariable long vehicleId, @RequestBody ConsumptionDto consumptionDto) {

        consumptionDto.setVehicleId(vehicleId);
        ConsumptionEntity consumptionEntity = new ConsumptionEntity(consumptionDto);
        ConsumptionEntity saved = consumptionRepository.save(consumptionEntity);

        return ResponseEntity.ok(new ConsumptionDto(saved));
    }

    @PutMapping("/{consumptionId}")
    public ResponseEntity<ConsumptionDto> updateConsumption(
            @PathVariable long vehicleId,
            @PathVariable long consumptionId,
            @RequestBody ConsumptionDto consumptionDto) {
        // no check if vehicle or stop actually exists. YOLO
        consumptionDto.setVehicleId(vehicleId);
        consumptionDto.setId(consumptionId);
        ConsumptionEntity consumptionEntity = new ConsumptionEntity(consumptionDto);
        ConsumptionEntity saved = consumptionRepository.save(consumptionEntity);

        return ResponseEntity.status(HttpStatus.CREATED).body(new ConsumptionDto(saved));
    }
}
