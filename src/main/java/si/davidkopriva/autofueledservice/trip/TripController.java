package si.davidkopriva.autofueledservice.trip;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import si.davidkopriva.autofueledservice.trip.entity.TripDto;
import si.davidkopriva.autofueledservice.trip.entity.TripEntity;

import java.util.List;

@RestController
@RequestMapping("/api/vehicle/{vehicleId}/trip")
public class TripController {

    private final TripService tripService;

    @Autowired
    public TripController(TripService tripService) {
        this.tripService = tripService;
    }

    @GetMapping()
    public List<TripDto> getAllTrips(@PathVariable long vehicleId) {
        return tripService.getAllVehicleTrips(vehicleId).stream().map(TripDto::new).toList();
    }

    @PostMapping()
    public ResponseEntity<TripDto> saveNewTrip(@PathVariable long vehicleId, @RequestBody TripDto tripDto) {
        tripDto.setVehicleId(vehicleId);
        TripEntity tripEntity = tripService.createNewTrip(tripDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(new TripDto(tripEntity));
    }

    @DeleteMapping()
    public ResponseEntity<TripDto> deleteAllVehicleTrips(@PathVariable long vehicleId) {
        tripService.deleteAllVehicleTrips(vehicleId);
        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }
}
