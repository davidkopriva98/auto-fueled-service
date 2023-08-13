package si.davidkopriva.autofueledservice.consumption;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import si.davidkopriva.autofueledservice.consumption.entity.ConsumptionAndStopDto;
import si.davidkopriva.autofueledservice.consumption.entity.ConsumptionEntity;
import si.davidkopriva.autofueledservice.stop.SimpleStopService;
import si.davidkopriva.autofueledservice.trip.TripService;

@Service("advancedConsumption")
public class AdvancedConsumptionService extends SimpleConsumptionService {
    private final SimpleStopService stopService;
    private final TripService tripService;

    @Autowired
    public AdvancedConsumptionService(ConsumptionRepository consumptionRepository, @Qualifier("simpleStop") SimpleStopService stopService, TripService tripService) {
        super(consumptionRepository);
        this.stopService = stopService;
        this.tripService = tripService;
    }

    @Transactional
    public ConsumptionEntity createNew(long vehicleId, ConsumptionAndStopDto consumptionAndStopDto) {
        consumptionAndStopDto.consumptionDto().setVehicleId(vehicleId);

        ConsumptionEntity consumptionEntity = new ConsumptionEntity(consumptionAndStopDto.consumptionDto());
        ConsumptionEntity saved = consumptionRepository.save(consumptionEntity);

        tripService.deleteAllVehicleTrips(vehicleId);

        consumptionAndStopDto.stopDto().setPartOfConsumptionId(saved.getId());

        stopService.createNewStop(vehicleId, consumptionAndStopDto.stopDto());
        stopService.updateDanglingStops(saved.getId(), consumptionAndStopDto.danglingStopIds());

        if (consumptionAndStopDto.danglingStopIds() != null && !consumptionAndStopDto.danglingStopIds().isEmpty()) {
            stopService.updateDanglingStops(saved.getId(), consumptionAndStopDto.danglingStopIds());
        }

        return saved;
    }


}
