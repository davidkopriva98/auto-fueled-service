package si.davidkopriva.autofueledservice.consumption;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import si.davidkopriva.autofueledservice.consumption.entity.ConsumptionBasicDto;
import si.davidkopriva.autofueledservice.consumption.entity.ConsumptionDto;
import si.davidkopriva.autofueledservice.consumption.entity.ConsumptionEntity;
import si.davidkopriva.autofueledservice.consumption.entity.ConsumptionStatisticsDto;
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
    public List<ConsumptionBasicDto> getAllConsumptions(
            @PathVariable long vehicleId, @RequestParam SortDirection sortDirection) {
        List<ConsumptionEntity> consumptionEntities =
                consumptionRepository.findByVehicleIdOrderByDateDesc(vehicleId);
        if (sortDirection == SortDirection.ASCENDING) {
            Collections.reverse(consumptionEntities);
        }
        if (!consumptionEntities.isEmpty()) {
            return consumptionEntities.stream().map(ConsumptionBasicDto::new).toList();
        } else {
            return Collections.emptyList();
        }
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
