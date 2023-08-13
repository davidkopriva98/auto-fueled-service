package si.davidkopriva.autofueledservice.stop;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import si.davidkopriva.autofueledservice.consumption.SimpleConsumptionService;
import si.davidkopriva.autofueledservice.consumption.entity.ConsumptionAndStopDto;
import si.davidkopriva.autofueledservice.consumption.entity.ConsumptionEntity;
import si.davidkopriva.autofueledservice.stop.entity.StopEntity;

@Service("advancedStop")
public class AdvancedStopService extends SimpleStopService {

    private final SimpleConsumptionService consumptionService;

    @Autowired
    public AdvancedStopService(StopRepository stopRepository, @Qualifier("simpleConsumption") SimpleConsumptionService consumptionService) {
        super(stopRepository);
        this.consumptionService = consumptionService;
    }

    @Transactional
    public StopEntity updateStopAndConsumption(long vehicleId, long stopId, long consumptionId, ConsumptionAndStopDto consumptionAndStopDto) {
        StopEntity updated = updateStop(vehicleId, stopId, consumptionAndStopDto.stopDto());

        consumptionAndStopDto.consumptionDto().setId(consumptionId);
        consumptionAndStopDto.consumptionDto().setVehicleId(vehicleId);
        ConsumptionEntity updatedConsumption = consumptionService.updateConsumption(consumptionAndStopDto.consumptionDto());

        return updated;
    }
}
