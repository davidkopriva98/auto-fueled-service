package si.davidkopriva.autofueledservice.map;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import si.davidkopriva.autofueledservice.map.entity.GHRoute;
import si.davidkopriva.autofueledservice.map.entity.NominatimGeocode;

@RestController
@RequestMapping("api/map")
public class MapController {

  private final MapService mapService;

  @Autowired
  public MapController(MapService mapService) {
    this.mapService = mapService;
  }

  @GetMapping("/geocoding")
  @Cacheable(value = "geocodeCache", key = "#address")
  public ResponseEntity<List<NominatimGeocode>> getGeocoding(@RequestParam String address) {

    List<NominatimGeocode> addresses = mapService.getGeocodeSearch(address);

    if (addresses == null) {
      return ResponseEntity.internalServerError().build();
    } else if (addresses.isEmpty()) {
      return ResponseEntity.noContent().build();
    } else {
      return ResponseEntity.ok(addresses);
    }
  }

  @GetMapping("/geocoding/reverse")
  @Cacheable(value = "geocodeCache", key = "#lat + ',' + #lon + ',' + #zoom")
  public ResponseEntity<NominatimGeocode> getReverseGeocoding(
      @RequestParam String lat,
      @RequestParam String lon,
      @RequestParam(required = false, defaultValue = "10") String zoom) {
    NominatimGeocode location = mapService.getReverseGeocoding(lat, lon, zoom);

    if (location == null) {
      return ResponseEntity.noContent().build();
    } else {
      return ResponseEntity.ok(location);
    }
  }

  @GetMapping("/directions")
  //@Cacheable(value = "directionsCache", key = "#fromLat + ',' + #fromLon + ',' + #toLat + ',' + #toLon + ',' + #waypointLat + ',' + #waypointLon")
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
