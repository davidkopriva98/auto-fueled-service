package si.davidkopriva.autofueledservice.migration;

import static si.davidkopriva.autofueledservice.helper.Converters.convertBase64ToFile;
import static si.davidkopriva.autofueledservice.helper.MimeDetector.getExtensionType;
import static si.davidkopriva.autofueledservice.minio.MinioService.IMAGE_FILE_NAME;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;
import javax.sql.DataSource;
import org.apache.tika.mime.MimeTypeException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Service;
import si.davidkopriva.autofueledservice.minio.MinioService;
import si.davidkopriva.autofueledservice.petrolstation.PetrolStationRepository;
import si.davidkopriva.autofueledservice.petrolstation.entity.PetrolStationEntity;
import si.davidkopriva.autofueledservice.vehicles.VehicleRepository;
import si.davidkopriva.autofueledservice.vehicles.entity.VehicleEntity;

@Service
public class MigrationService {

  private final VehicleRepository vehicleRepository;
  private final PetrolStationRepository petrolStationRepository;
  private final MinioService minioService;
  private final DataSource dataSource;

  @Autowired
  public MigrationService(
      VehicleRepository vehicleRepository,
      MinioService minioService,
      PetrolStationRepository petrolStationRepository,
      DataSource dataSource) {
    this.vehicleRepository = vehicleRepository;
    this.minioService = minioService;
    this.petrolStationRepository = petrolStationRepository;
    this.dataSource = dataSource;
  }

  /*public void changeVehicleImagesLocation() {
    List<VehicleEntity> vehicles = vehicleRepository.findByImageIsNotNull();

    vehicles.forEach(
        vehicle -> {
          String vehicleImage = vehicle.getImage();
          if (vehicleImage != null) {
            String contentType = vehicleImage.split(";")[0].split(":")[1];
            String base64String = vehicleImage.split(";")[1].split(",")[1];
            try {
              File file = convertBase64ToFile(base64String);
              minioService.uploadFile(
                  new FileInputStream(file),
                  file.length(),
                  contentType,
                  IMAGE_FILE_NAME + getExtensionType(contentType),
                  "vehicle/" + vehicle.getId());
            } catch (IOException | MimeTypeException e) {
              System.out.println("An error occurred: " + e.getMessage());
            }
          }
        });
  }

  public void changePetrolStationImagesLocation() {
    List<PetrolStationEntity> ps = petrolStationRepository.findByImageIsNotNull();

    ps.forEach(
        petrolStation -> {
          String petrolStationImage = petrolStation.getImage();
          if (petrolStationImage != null) {
            String contentType = petrolStationImage.split(";")[0].split(":")[1];
            String base64String = petrolStationImage.split(";")[1].split(",")[1];
            try {
              File file = convertBase64ToFile(base64String);
              minioService.uploadFile(
                  new FileInputStream(file),
                  file.length(),
                  contentType,
                  IMAGE_FILE_NAME + getExtensionType(contentType),
                  "petrol-station/" + petrolStation.getId());
            } catch (IOException | MimeTypeException e) {
              System.out.println("An error occurred: " + e.getMessage());
            }
          }
        });
  }*/

  public void loadDataFromFileV24() {
    ResourceDatabasePopulator resourceDatabasePopulator =
        new ResourceDatabasePopulator(
            false, false, "UTF-8", new ClassPathResource("sql/V24_data.sql"));
    resourceDatabasePopulator.execute(dataSource);
  }
}
