package si.davidkopriva.autofueledservice.migration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/migrate")
public class MigrationController {

  private final MigrationService migrationService;

  @Autowired
  public MigrationController(MigrationService migrationService) {
    this.migrationService = migrationService;
  }

  @PostMapping("/{migrateVersion}")
  public ResponseEntity<Object> migrateTo(@PathVariable int migrateVersion) {
    if (migrateVersion == 24) {
      // migrationService.changeVehicleImagesLocation();
      // migrationService.changePetrolStationImagesLocation();
      migrationService.loadDataFromFileV24();

      return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    } else if (migrateVersion == 32) {
      migrationService.addMinioImageTags();
    }
    return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).build();
  }
}
