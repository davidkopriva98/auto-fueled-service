package si.davidkopriva.autofueledservice.routes;

import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import si.davidkopriva.autofueledservice.exception.ResourceNotFoundException;
import si.davidkopriva.autofueledservice.routes.entity.RouteDto;
import si.davidkopriva.autofueledservice.routes.entity.RouteEntity;

@RestController
@RequestMapping("/api/routes")
public class RoutesController {

  private final RoutesService routesService;

  @Autowired
  public RoutesController(RoutesService routesService) {
    this.routesService = routesService;
  }

  @GetMapping()
  @Cacheable(value = "allRoutes")
  public ResponseEntity<List<RouteDto>> getAllRoutes(
      @RequestParam(defaultValue = "", required = false) String location) {
    List<RouteDto> trips;
    if (location != null && !location.isEmpty()) {
      trips = routesService.getAllRoutes(location).stream().map(RouteDto::new).toList();
    } else {
      trips = routesService.getAllRoutes().stream().map(RouteDto::new).toList();
    }

    if (trips.isEmpty()) {
      return ResponseEntity.noContent().build();
    }
    return ResponseEntity.ok(trips);
  }

  @GetMapping("/locations")
  public ResponseEntity<Set<String>> getRouteLocations() {
    Set<String> locations = routesService.getAllRouteStartAndFinishLocations();

    if (locations.isEmpty()) {
      return ResponseEntity.noContent().build();
    }

    return ResponseEntity.ok(locations);
  }

  @GetMapping("/{id}")
  public ResponseEntity<RouteDto> getRoute(@PathVariable Long id) throws ResourceNotFoundException {
    RouteEntity response = routesService.getRoute(id);

    return ResponseEntity.ok(new RouteDto(response));
  }

  @PostMapping()
  @CacheEvict(value = "allRoutes", allEntries = true)
  public ResponseEntity<RouteDto> saveNewRoute(@RequestBody RouteDto routeDto) {
    RouteEntity routeEntity = routesService.createNewRoute(routeDto);
    return ResponseEntity.status(HttpStatus.CREATED).body(new RouteDto(routeEntity));
  }

  @PostMapping("/connect/{vehicleId}")
  @CacheEvict(value = "allRoutes", allEntries = true)
  public ResponseEntity<RouteDto> saveNewConnectedTrip(
      @PathVariable long vehicleId, @RequestBody RouteDto routeDto) throws ResourceNotFoundException {
    routesService.connectRouteToVehicle(routeDto, vehicleId);

    return ResponseEntity.status(HttpStatus.CREATED).build();
  }

  @GetMapping("/unlink")
  @CacheEvict(value = "allRoutes", allEntries = true)
  public ResponseEntity<RouteDto> saveNewConnectedTrip(
      @RequestParam long routeId, @RequestParam long vehicleId) throws ResourceNotFoundException {
    routesService.unlinkRoute(routeId, vehicleId);

    return ResponseEntity.status(HttpStatus.ACCEPTED).build();
  }

  @PostMapping("/{routeId}/link/{vehicleId}")
  @CacheEvict(value = "allRoutes", allEntries = true)
  public ResponseEntity<RouteDto> linkRouteToVehicle(
      @PathVariable long routeId, @PathVariable long vehicleId) throws ResourceNotFoundException {
    routesService.linkRoute(routeId, vehicleId);

    return ResponseEntity.status(HttpStatus.ACCEPTED).build();
  }

  @PutMapping("/{routeId}")
  @CacheEvict(value = "allRoutes", allEntries = true)
  public ResponseEntity<RouteDto> updateTrip(
      @PathVariable long routeId, @RequestBody RouteDto routeDto) {
    RouteEntity routeEntity = routesService.updateRoute(routeId, routeDto);
    return ResponseEntity.status(HttpStatus.CREATED).body(new RouteDto(routeEntity));
  }

  @DeleteMapping("/{routeId}")
  @CacheEvict(value = "allRoutes", allEntries = true)
  public ResponseEntity<RouteDto> deleteVehicleTrip(@PathVariable long routeId) {
    routesService.deleteRoute(routeId);
    return ResponseEntity.status(HttpStatus.ACCEPTED).build();
  }
}
