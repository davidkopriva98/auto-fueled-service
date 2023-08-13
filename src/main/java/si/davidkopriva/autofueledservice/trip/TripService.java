package si.davidkopriva.autofueledservice.trip;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import si.davidkopriva.autofueledservice.trip.entity.TripDto;
import si.davidkopriva.autofueledservice.trip.entity.TripEntity;

import java.util.List;

@Service
public class TripService {

    private final TripRepository tripRepository;

    @Autowired
    public TripService(TripRepository tripRepository) {
        this.tripRepository = tripRepository;
    }

    public List<TripEntity> getAllVehicleTrips(long vehicleId) {
        return tripRepository.findByVehicleId(vehicleId);
    }

    public TripEntity createNewTrip(TripDto tripDto) {
        return tripRepository.save(new TripEntity(tripDto));
    }

    public void deleteAllVehicleTrips(long vehicleId) {
        List<TripEntity> trips = tripRepository.findByVehicleId(vehicleId);
        tripRepository.deleteAll(trips);
    }
}
