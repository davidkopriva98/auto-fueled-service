package si.davidkopriva.autofueledservice.trip;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import si.davidkopriva.autofueledservice.exception.ResourceNotFoundException;
import si.davidkopriva.autofueledservice.trip.entity.TripDto;
import si.davidkopriva.autofueledservice.trip.entity.TripEntity;

@RestController
@RequestMapping("/api/vehicle/{vehicleId}/trip")
public class TripController {

  private final TripService tripService;

  @Autowired
  public TripController(TripService tripService) {
    this.tripService = tripService;
  }

  @GetMapping("/{tripId}")
  public TripDto getTrip(@PathVariable long vehicleId, @PathVariable long tripId)
      throws ResourceNotFoundException {
    return new TripDto(tripService.getTrip(tripId));
  }

  @GetMapping()
  public List<TripDto> getAllTrips(@PathVariable long vehicleId) {
    return tripService.getAllVehicleTrips(vehicleId).stream().map(TripDto::new).toList();
  }

  @PostMapping()
  public ResponseEntity<TripDto> saveNewTrip(
      @PathVariable long vehicleId, @RequestBody TripDto tripDto) {
    tripDto.setVehicleId(vehicleId);
    TripEntity tripEntity = tripService.createNewTrip(tripDto);
    return ResponseEntity.status(HttpStatus.CREATED).body(new TripDto(tripEntity));
  }

  @PutMapping("/{tripId}")
  public ResponseEntity<TripDto> updateTrip(
      @PathVariable long vehicleId, @PathVariable long tripId, @RequestBody TripDto tripDto) {
    tripDto.setVehicleId(vehicleId);
    tripDto.setId(tripId);
    TripEntity tripEntity = tripService.createNewTrip(tripDto);
    return ResponseEntity.status(HttpStatus.CREATED).body(new TripDto(tripEntity));
  }

  @DeleteMapping("/{tripId}")
  public ResponseEntity<TripDto> deleteVehicleTrip(
      @PathVariable long vehicleId, @PathVariable long tripId) {
    tripService.deleteTrip(tripId);
    return ResponseEntity.status(HttpStatus.ACCEPTED).build();
  }

  @DeleteMapping()
  public ResponseEntity<TripDto> deleteAllVehicleTrips(@PathVariable long vehicleId) {
    tripService.deleteAllVehicleTrips(vehicleId);
    return ResponseEntity.status(HttpStatus.ACCEPTED).build();
  }
}
