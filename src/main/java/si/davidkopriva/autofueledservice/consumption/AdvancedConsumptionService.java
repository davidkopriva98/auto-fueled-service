package si.davidkopriva.autofueledservice.consumption;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import si.davidkopriva.autofueledservice.consumption.entity.ConsumptionAndStopDto;
import si.davidkopriva.autofueledservice.consumption.entity.ConsumptionEntity;
import si.davidkopriva.autofueledservice.routes.RoutesService;
import si.davidkopriva.autofueledservice.stop.SimpleStopService;

@Service("advancedConsumption")
public class AdvancedConsumptionService extends SimpleConsumptionService {
  private final SimpleStopService stopService;
  private final RoutesService routesService;

  @Autowired
  public AdvancedConsumptionService(
      ConsumptionRepository consumptionRepository,
      @Qualifier("simpleStop") SimpleStopService stopService,
      RoutesService routesService) {
    super(consumptionRepository);
    this.stopService = stopService;
    this.routesService = routesService;
  }

  @Transactional
  public ConsumptionEntity createNew(long vehicleId, ConsumptionAndStopDto consumptionAndStopDto) {
    consumptionAndStopDto.consumptionDto().setVehicleId(vehicleId);

    ConsumptionEntity consumptionEntity =
        new ConsumptionEntity(consumptionAndStopDto.consumptionDto());
    ConsumptionEntity saved = consumptionRepository.save(consumptionEntity);

    routesService.deleteAllConnectedTemporaryRoutes(vehicleId);

    consumptionAndStopDto.stopDto().setPartOfConsumptionId(saved.getId());

    stopService.createNewStop(vehicleId, consumptionAndStopDto.stopDto());
    stopService.updateDanglingStops(saved.getId(), consumptionAndStopDto.danglingStopIds());

    if (consumptionAndStopDto.danglingStopIds() != null
        && !consumptionAndStopDto.danglingStopIds().isEmpty()) {
      stopService.updateDanglingStops(saved.getId(), consumptionAndStopDto.danglingStopIds());
    }

    return saved;
  }
}
