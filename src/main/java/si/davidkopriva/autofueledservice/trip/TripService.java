package si.davidkopriva.autofueledservice.trip;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import si.davidkopriva.autofueledservice.exception.ResourceNotFoundException;
import si.davidkopriva.autofueledservice.trip.entity.TripDto;
import si.davidkopriva.autofueledservice.trip.entity.TripEntity;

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

  public TripEntity getTrip(long tripId) throws ResourceNotFoundException {
    return tripRepository
        .findById(tripId)
        .orElseThrow(() -> new ResourceNotFoundException("Trip not found"));
  }

  public void deleteTrip(long tripId) {
    tripRepository.deleteById(tripId);
  }

  public void deleteAllVehicleTrips(long vehicleId) {
    List<TripEntity> trips = tripRepository.findByVehicleId(vehicleId);
    tripRepository.deleteAll(trips);
  }
}
