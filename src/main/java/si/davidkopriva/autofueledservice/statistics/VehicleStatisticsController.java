package si.davidkopriva.autofueledservice.statistics;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import si.davidkopriva.autofueledservice.statistics.entity.VehicleStatisticsDto;

@RestController
@RequestMapping("/api/vehicle/{vehicleId}/statistics")
public class VehicleStatisticsController {

  private final VehicleStatisticsService vehicleStatisticsService;

  @Autowired
  public VehicleStatisticsController(VehicleStatisticsService vehicleStatisticsService) {
    this.vehicleStatisticsService = vehicleStatisticsService;
  }

  @GetMapping()
  @Cacheable(
      value = "vehicleStatistics",
      key = "#vehicleId + '-' + (#period != null ? #period : 'all')")
  public ResponseEntity<VehicleStatisticsDto> getVehicleStatistics(
      @PathVariable long vehicleId, @RequestParam(defaultValue = "all") String period) {
    return ResponseEntity.ok(vehicleStatisticsService.getVehicleStatistics(vehicleId, period));
  }
}
