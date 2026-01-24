package si.davidkopriva.autofueledservice.routes;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import si.davidkopriva.autofueledservice.exception.ResourceNotFoundException;
import si.davidkopriva.autofueledservice.routes.entity.RouteDto;
import si.davidkopriva.autofueledservice.routes.entity.RouteEntity;
import si.davidkopriva.autofueledservice.vehicles.VehicleRepository;
import si.davidkopriva.autofueledservice.vehicles.entity.VehicleEntity;

@Service
public class RoutesService {

  private final RoutesRepository routesRepository;
  private final VehicleRepository vehicleRepository;

  @Autowired
  public RoutesService(RoutesRepository routesRepository, VehicleRepository vehicleRepository) {
    this.routesRepository = routesRepository;
    this.vehicleRepository = vehicleRepository;
  }

  public RouteEntity createNewRoute(RouteDto routeDto) {
    return routesRepository.save(new RouteEntity(routeDto));
  }

  public RouteEntity updateRoute(long routeId, RouteDto routeDto) {
    RouteEntity routeEntity = new RouteEntity(routeDto);
    routeEntity.setId(routeId);
    return routesRepository.save(routeEntity);
  }

  @Transactional
  public void connectRouteToVehicle(RouteDto routeDto, long vehicleId)
      throws ResourceNotFoundException {
    RouteEntity routeEntity = routesRepository.save(new RouteEntity(routeDto));
    Optional<VehicleEntity> vehicleEntity = this.vehicleRepository.findById(vehicleId);

    if (vehicleEntity.isPresent()) {
      VehicleEntity vehicle = vehicleEntity.get();
      vehicle.getSavedRoutes().add(routeEntity);
      this.vehicleRepository.save(vehicle);
    } else {
      throw new ResourceNotFoundException("Vehicle not found.");
    }
  }

  public RouteEntity getRoute(long routeId) throws ResourceNotFoundException {
    return routesRepository
        .findById(routeId)
        .orElseThrow(() -> new ResourceNotFoundException("Route not found"));
  }

  public List<RouteEntity> getAllRoutes() {
    return routesRepository.findAllByTemporaryIsFalseOrderByStartLocationNameAsc();
  }

  public List<RouteEntity> getAllRoutes(String location) {
    return routesRepository.findAllByStartLocationNameIsOrEndLocationNameIsAndTemporaryIsFalseOrderByStartLocationNameAsc(
        location, location);
  }

  public Set<String> getAllRouteStartAndFinishLocations() {
    return new HashSet<>(routesRepository.getLocations());
  }

  public void deleteRoute(long tripId) {
    routesRepository.deleteById(tripId);
  }

  public void unlinkRoute(long routeId, long vehicleId) throws ResourceNotFoundException {
    Optional<VehicleEntity> vehicleEntity = this.vehicleRepository.findById(vehicleId);

    if (vehicleEntity.isPresent()) {
      VehicleEntity vehicle = vehicleEntity.get();
      Optional<RouteEntity> trip =
          vehicle.getSavedRoutes().stream().filter(entity -> entity.getId() == routeId).findFirst();
      trip.ifPresent(tripEntity -> vehicle.getSavedRoutes().remove(tripEntity));
      this.vehicleRepository.save(vehicle);
    } else {
      throw new ResourceNotFoundException("Vehicle not found.");
    }
  }

  public void linkRoute(long routeId, long vehicleId) throws ResourceNotFoundException {
    Optional<VehicleEntity> vehicleEntity = this.vehicleRepository.findById(vehicleId);
    RouteEntity routeEntity = this.routesRepository.getReferenceById(routeId);

    if (vehicleEntity.isPresent()) {
      VehicleEntity vehicle = vehicleEntity.get();
      vehicle.getSavedRoutes().add(routeEntity);
      this.vehicleRepository.save(vehicle);
    } else {
      throw new ResourceNotFoundException("Vehicle not found.");
    }
  }

  public void deleteAllConnectedTemporaryRoutes(long vehicleId) {
    Optional<VehicleEntity> vehicleEntity = vehicleRepository.findById(vehicleId);
    vehicleEntity.ifPresent(
        entity -> {
          if (entity.getSavedRoutes() != null) {
            entity
                .getSavedRoutes()
                .forEach(
                    trip -> {
                      if (trip.isTemporary()) {
                        deleteRoute(trip.getId());
                      }
                    });
            entity.setSavedRoutes(null);
            vehicleRepository.save(entity);
          }
        });
  }
}
