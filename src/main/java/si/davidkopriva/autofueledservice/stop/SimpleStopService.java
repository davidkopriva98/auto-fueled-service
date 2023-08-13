package si.davidkopriva.autofueledservice.stop;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import si.davidkopriva.autofueledservice.consumption.entity.ConsumptionEntity;
import si.davidkopriva.autofueledservice.exception.ResourceNotFoundException;
import si.davidkopriva.autofueledservice.stop.entity.StopDto;
import si.davidkopriva.autofueledservice.stop.entity.StopEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service("simpleStop")
public class SimpleStopService {

    protected final StopRepository stopRepository;

    @Autowired
    public SimpleStopService(StopRepository stopRepository) {
        this.stopRepository = stopRepository;
    }

    public StopDto getStop(long stopId) throws ResourceNotFoundException {
        StopEntity stopEntity = stopRepository
                .findById(stopId)
                .orElseThrow(() -> new ResourceNotFoundException("Stop not found."));
        return new StopDto(stopEntity);
    }

    public List<StopDto> getDanglingStops(long vehicleId) {
        List<StopEntity> stops =
                stopRepository.findAllByVehicleIdAndPartOfConsumptionId(vehicleId, null);
        List<StopDto> stopDtos = new ArrayList<>();
        if (!stops.isEmpty()) {
            stopDtos.addAll(stops.stream().map(StopDto::new).toList());
        }
        return stopDtos;
    }

    public List<StopDto> getAllVehicleStops(long vehicleId) {
        List<StopEntity> stops = stopRepository.findAllByVehicleId(vehicleId);
        List<StopDto> stopDtos = new ArrayList<>();
        if (!stops.isEmpty()) {
            stopDtos.addAll(stops.stream().map(StopDto::new).toList());
        }
        return stopDtos;
    }

    public StopEntity createNewStop(long vehicleId, StopDto stopDto) {
        stopDto.setVehicleId(vehicleId);

        StopEntity stopEntity = new StopEntity(stopDto);
        return stopRepository.save(stopEntity);
    }

    public StopEntity updateStop(long vehicleId, long stopId, StopDto stopDto) {
        stopDto.setVehicleId(vehicleId);
        stopDto.setId(stopId);

        StopEntity stopEntity = new StopEntity(stopDto);
        return stopRepository.save(stopEntity);
    }

    public int updateDanglingStops(long consumptionId, List<Long> dangling) {
        ConsumptionEntity consumptionEntity = new ConsumptionEntity();
        consumptionEntity.setId(consumptionId);

        List<StopEntity> updatedStops = new ArrayList<>();
        dangling.forEach(
                stopId -> {
                    Optional<StopEntity> stop = stopRepository.findById(stopId);
                    if (stop.isPresent()) {
                        stop.get().setPartOfConsumption(consumptionEntity);
                        updatedStops.add(stop.get());
                    }
                });
        stopRepository.saveAll(updatedStops);
        return updatedStops.size();
    }
}
