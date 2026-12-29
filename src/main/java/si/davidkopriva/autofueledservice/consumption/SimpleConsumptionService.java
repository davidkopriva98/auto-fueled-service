package si.davidkopriva.autofueledservice.consumption;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import si.davidkopriva.autofueledservice.consumption.entity.ConsumptionDto;
import si.davidkopriva.autofueledservice.consumption.entity.ConsumptionEntity;
import si.davidkopriva.autofueledservice.exception.ResourceNotFoundException;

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
}
