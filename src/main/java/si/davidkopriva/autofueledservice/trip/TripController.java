package si.davidkopriva.autofueledservice.trip;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import si.davidkopriva.autofueledservice.trip.entity.TripDto;
import si.davidkopriva.autofueledservice.trip.entity.TripEntity;

@RestController
@RequestMapping("/api/vehicle/{vehicleId}/trip")
public class TripController {

  private final TripRepository tripRepository;

  @Autowired
  public TripController(TripRepository tripRepository) {
    this.tripRepository = tripRepository;
  }

  @GetMapping()
  public List<TripDto> getAllTrips(@PathVariable long vehicleId) {
    return tripRepository.findByVehicleId(vehicleId).stream().map(TripDto::new).toList();
  }

  @PostMapping()
  public ResponseEntity<TripDto> saveNewTrip(@PathVariable long vehicleId, @RequestBody TripDto tyreDto) {
    tyreDto.setVehicleId(vehicleId);
    TripEntity tripEntity = tripRepository.save(new TripEntity(tyreDto));
    return ResponseEntity.ok(new TripDto(tripEntity));
  }

  @DeleteMapping()
  public ResponseEntity<TripDto> deleteAllVehicleTrips(@PathVariable long vehicleId) {
    List<TripEntity> trips = tripRepository.findByVehicleId(vehicleId);
    tripRepository.deleteAll(trips);
    return ResponseEntity.status(HttpStatus.ACCEPTED).build();
  }
}
