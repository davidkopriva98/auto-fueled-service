package si.davidkopriva.autofueledservice.map;

import com.graphhopper.api.model.GHGeocodingEntry;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import si.davidkopriva.autofueledservice.map.entity.GHRoute;

@RestController
@RequestMapping("api/map")
public class MapController {

  private final MapService mapService;

  @Autowired
  public MapController(MapService mapService) {
    this.mapService = mapService;
  }

  @GetMapping("/geocoding")
  public ResponseEntity<List<GHGeocodingEntry>> getGeocoding(@RequestParam String address) {

    List<GHGeocodingEntry> addresses = mapService.getGeocoding(address);

    if (addresses.isEmpty()) {
      return ResponseEntity.noContent().build();
    } else {
      return ResponseEntity.ok(addresses);
    }
  }

  @GetMapping("/geocoding/reverse")
  public ResponseEntity<List<GHGeocodingEntry>> getReverseGeocoding(
      @RequestParam double lat, @RequestParam double lon) {
    List<GHGeocodingEntry> addresses = mapService.getReverseGeocoding(lat, lon);

    if (addresses.isEmpty()) {
      return ResponseEntity.noContent().build();
    } else {
      return ResponseEntity.ok(addresses);
    }
  }

  @GetMapping("/directions")
  public ResponseEntity<List<GHRoute>> getDirections(
      @RequestParam double fromLat,
      @RequestParam double fromLon,
      @RequestParam double toLat,
      @RequestParam double toLon,
      @RequestParam(required = false) Double waypointLat,
      @RequestParam(required = false) Double waypointLon) {
    System.out.println("Get directions");
    List<GHRoute> directions =
        mapService.postRouting(fromLat, fromLon, toLat, toLon, waypointLat, waypointLon);
    if (directions.isEmpty()) {
      return ResponseEntity.noContent().build();
    } else {
      return ResponseEntity.ok(directions);
    }
  }
}
