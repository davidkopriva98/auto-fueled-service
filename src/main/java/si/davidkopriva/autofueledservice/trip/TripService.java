package si.davidkopriva.autofueledservice.trip;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import si.davidkopriva.autofueledservice.exception.ResourceNotFoundException;
import si.davidkopriva.autofueledservice.trip.entity.TripDto;
import si.davidkopriva.autofueledservice.trip.entity.TripEntity;
import si.davidkopriva.autofueledservice.vehicles.VehicleRepository;
import si.davidkopriva.autofueledservice.vehicles.entity.VehicleEntity;

@Service
public class TripService {

  private final TripRepository tripRepository;
  private final VehicleRepository vehicleRepository;

  @Autowired
  public TripService(TripRepository tripRepository, VehicleRepository vehicleRepository) {
    this.tripRepository = tripRepository;
    this.vehicleRepository = vehicleRepository;
  }

  public TripEntity createNewTrip(TripDto tripDto) {
    return tripRepository.save(new TripEntity(tripDto));
  }

  public TripEntity updateTrip(long tripId, TripDto tripDto) {
    TripEntity tripEntity = new TripEntity(tripDto);
    tripEntity.setId(tripId);
    return tripRepository.save(tripEntity);
  }

  @Transactional
  public void connectTripToVehicle(TripDto tripDto, long vehicleId)
      throws ResourceNotFoundException {
    TripEntity tripEntity = tripRepository.save(new TripEntity(tripDto));
    Optional<VehicleEntity> vehicleEntity = this.vehicleRepository.findById(vehicleId);

    if (vehicleEntity.isPresent()) {
      VehicleEntity vehicle = vehicleEntity.get();
      vehicle.getSavedTrips().add(tripEntity);
      this.vehicleRepository.save(vehicle);
    } else {
      throw new ResourceNotFoundException("Vehicle not found.");
    }
  }

  public TripEntity getTrip(long tripId) throws ResourceNotFoundException {
    return tripRepository
        .findById(tripId)
        .orElseThrow(() -> new ResourceNotFoundException("Trip not found"));
  }

  public List<TripEntity> getAllTrips() {
    return tripRepository.findAllByTemporaryIsFalseOrderByNameAsc();
  }

  public List<TripEntity> getAllTrips(String location) {
    return tripRepository.findAllByStartIsOrFinishIsAndTemporaryIsFalseOrderByNameAsc(
        location, location);
  }

  public Set<String> getAllTripStartAndFinishLocations() {
    return new HashSet<>(tripRepository.getLocations());
  }

  public void deleteTrip(long tripId) {
    tripRepository.deleteById(tripId);
  }

  public void unlinkTrip(long tripId, long vehicleId) throws ResourceNotFoundException {
    Optional<VehicleEntity> vehicleEntity = this.vehicleRepository.findById(vehicleId);

    if (vehicleEntity.isPresent()) {
      VehicleEntity vehicle = vehicleEntity.get();
      Optional<TripEntity> trip =
          vehicle.getSavedTrips().stream().filter(entity -> entity.getId() == tripId).findFirst();
      trip.ifPresent(tripEntity -> vehicle.getSavedTrips().remove(tripEntity));
      this.vehicleRepository.save(vehicle);
    } else {
      throw new ResourceNotFoundException("Vehicle not found.");
    }
  }

  public void deleteAllConnectedTemporaryTrips(long vehicleId) {
    Optional<VehicleEntity> vehicleEntity = vehicleRepository.findById(vehicleId);
    vehicleEntity.ifPresent(
        entity -> {
          if (entity.getSavedTrips() != null) {
            entity
                .getSavedTrips()
                .forEach(
                    trip -> {
                      if (trip.isTemporary()) {
                        deleteTrip(trip.getId());
                      }
                    });
            entity.setSavedTrips(null);
            vehicleRepository.save(entity);
          }
        });
  }
}
