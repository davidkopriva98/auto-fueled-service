package si.davidkopriva.autofueledservice.goriva;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import si.davidkopriva.autofueledservice.goriva.entity.FuelPrices;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/goriva/search")
public class GorivaController {

  private final GorivaService gorivaService;

  @Autowired
  public GorivaController(GorivaService gorivaService) {
    this.gorivaService = gorivaService;
  }

  @GetMapping()
  public ResponseEntity<List<FuelPrices>> getNearestFuelPrices(
      @RequestParam double lat,
      @RequestParam double lng,
      @RequestParam(defaultValue = "1000") int radius) {

    try {
      List<FuelPrices> fuelPrices = this.gorivaService.getFuelPrice(lat, lng, radius);

      if (fuelPrices == null) {
        return ResponseEntity.noContent().build();
      } else {
        return ResponseEntity.ok(fuelPrices);
      }
    } catch (IOException | InterruptedException e) {
      return ResponseEntity.internalServerError().build();
    }
  }
}
