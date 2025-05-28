package si.davidkopriva.autofueledservice.trip;

import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import si.davidkopriva.autofueledservice.exception.ResourceNotFoundException;
import si.davidkopriva.autofueledservice.trip.entity.TripDto;
import si.davidkopriva.autofueledservice.trip.entity.TripEntity;

@RestController
@RequestMapping("/api/trip")
public class TripController {

  private final TripService tripService;

  @Autowired
  public TripController(TripService tripService) {
    this.tripService = tripService;
  }

  @GetMapping()
  @Cacheable(value = "allTrips")
  public ResponseEntity<List<TripDto>> getAllTrips(
      @RequestParam(defaultValue = "", required = false) String location) {
    List<TripDto> trips;
    if (location != null && !location.isEmpty()) {
      trips = tripService.getAllTrips(location).stream().map(TripDto::new).toList();
    } else {
      trips = tripService.getAllTrips().stream().map(TripDto::new).toList();
    }

    if (trips.isEmpty()) {
      return ResponseEntity.noContent().build();
    }
    return ResponseEntity.ok(trips);
  }

  @GetMapping("/locations")
  public ResponseEntity<Set<String>> getTripLocations() {
    Set<String> locations = tripService.getAllTripStartAndFinishLocations();

    if (locations.isEmpty()) {
      return ResponseEntity.noContent().build();
    }

    return ResponseEntity.ok(locations);
  }

  @GetMapping("/{id}")
  public ResponseEntity<TripDto> getTrip(@PathVariable Long id) throws ResourceNotFoundException {
    TripEntity response = tripService.getTrip(id);

    return ResponseEntity.ok(new TripDto(response));
  }

  @PostMapping()
  @CacheEvict(value = "allTrips", allEntries = true)
  public ResponseEntity<TripDto> saveNewTrip(@RequestBody TripDto tripDto) {
    TripEntity tripEntity = tripService.createNewTrip(tripDto);
    return ResponseEntity.status(HttpStatus.CREATED).body(new TripDto(tripEntity));
  }

  @PostMapping("/connect/{vehicleId}")
  @CacheEvict(value = "allTrips", allEntries = true)
  public ResponseEntity<TripDto> saveNewConnectedTrip(
      @PathVariable long vehicleId, @RequestBody TripDto tripDto) throws ResourceNotFoundException {
    tripService.connectTripToVehicle(tripDto, vehicleId);

    return ResponseEntity.status(HttpStatus.CREATED).build();
  }

  @GetMapping("/unlink")
  @CacheEvict(value = "allTrips", allEntries = true)
  public ResponseEntity<TripDto> saveNewConnectedTrip(
      @RequestParam long tripId, @RequestParam long vehicleId) throws ResourceNotFoundException {
    tripService.unlinkTrip(tripId, vehicleId);

    return ResponseEntity.status(HttpStatus.ACCEPTED).build();
  }

  @PutMapping("/{tripId}")
  @CacheEvict(value = "allTrips", allEntries = true)
  public ResponseEntity<TripDto> updateTrip(
      @PathVariable long tripId, @RequestBody TripDto tripDto) {
    TripEntity tripEntity = tripService.updateTrip(tripId, tripDto);
    return ResponseEntity.status(HttpStatus.CREATED).body(new TripDto(tripEntity));
  }

  @DeleteMapping("/{tripId}")
  @CacheEvict(value = "allTrips", allEntries = true)
  public ResponseEntity<TripDto> deleteVehicleTrip(@PathVariable long tripId) {
    tripService.deleteTrip(tripId);
    return ResponseEntity.status(HttpStatus.ACCEPTED).build();
  }
}
