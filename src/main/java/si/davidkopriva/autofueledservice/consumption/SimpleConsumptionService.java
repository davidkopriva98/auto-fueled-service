package si.davidkopriva.autofueledservice.consumption;

import java.util.List;
import java.util.OptionalDouble;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import si.davidkopriva.autofueledservice.consumption.entity.ConsumptionDto;
import si.davidkopriva.autofueledservice.consumption.entity.ConsumptionEntity;
import si.davidkopriva.autofueledservice.consumption.entity.ConsumptionStatisticsDto;
import si.davidkopriva.autofueledservice.exception.ResourceNotFoundException;
import si.davidkopriva.autofueledservice.stop.entity.StopEntity;

@Service("simpleConsumption")
public class SimpleConsumptionService {

    protected final ConsumptionRepository consumptionRepository;

    @Autowired
    public SimpleConsumptionService(ConsumptionRepository consumptionRepository) {
        this.consumptionRepository = consumptionRepository;
    }

    public ConsumptionEntity getConsumption(long consumptionId) throws ResourceNotFoundException {
        return consumptionRepository
                .findById(consumptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Consumption not found"));
    }

    public ConsumptionEntity updateConsumption(ConsumptionDto consumptionDto) {
        ConsumptionEntity consumptionEntity = new ConsumptionEntity(consumptionDto);
        return consumptionRepository.save(consumptionEntity);
    }

    public void deleteConsumption(long consumptionId) throws ResourceNotFoundException {
        ConsumptionEntity consumptionEntity = getConsumption(consumptionId);
        consumptionRepository.delete(consumptionEntity);
    }

    public int countAllConsumptions(long vehicleId) {
        return consumptionRepository.countAllByVehicleId(vehicleId);
    }

    public List<ConsumptionEntity>  getAllConsumptionsWithPageable(long vehicleId, Pageable pageable) {
        return consumptionRepository.findByVehicleId(vehicleId, pageable);
    }

    public List<ConsumptionEntity> getAllConsumptionsDateDesc(long vehicleId) {
        return consumptionRepository.findByVehicleIdOrderByDateDesc(vehicleId);
    }

    public ConsumptionEntity getLatestConsumption(long vehicleId) throws ResourceNotFoundException {
        return consumptionRepository
                .findTopConsumptionEntityByVehicleIdOrderByEndKilometresDesc(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Consumption not found"));
    }

    public ConsumptionStatisticsDto getStatistics(long vehicleId) throws ResourceNotFoundException {
        List<ConsumptionEntity> consumptionEntities =
                consumptionRepository.findByVehicleIdOrderByConsumptionDesc(vehicleId).stream()
                        .filter(consumption -> !consumption.isFirstFuel())
                        .toList();

        if (consumptionEntities.isEmpty()) {
            throw new ResourceNotFoundException("Consumptions not found");
        }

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
        return statisticsDto;
    }
}
