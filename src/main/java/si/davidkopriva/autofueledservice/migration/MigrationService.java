package si.davidkopriva.autofueledservice.migration;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Service;
import si.davidkopriva.autofueledservice.minio.MinioService;
import si.davidkopriva.autofueledservice.minio.entity.MinioItemNameDto;
import si.davidkopriva.autofueledservice.petrolstation.PetrolStationRepository;
import si.davidkopriva.autofueledservice.vehicles.VehicleRepository;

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

  public void addMinioImageTags() {
    List<MinioItemNameDto> pss = minioService.getDirFiles("petrol-station");
    pss.forEach(this::handleImage);
    pss = minioService.getDirFiles("vehicle");
    pss.forEach(this::handleImage);
  }

  private void handleImage(MinioItemNameDto ps) {
    try {
      BufferedImage image = ImageIO.read(minioService.downloadFile(ps.name()));
      if (image != null) {
        int width = image.getWidth();
        int height = image.getHeight();
        System.out.println("Image " + ps.name() + " has " + width + " x " + height);
        minioService.addTagsToFile(
            ps.name(),
            Map.ofEntries(Map.entry("width", "" + width), Map.entry("height", "" + height)));
      } else {
        System.out.println("ERROR: Image " + ps.name() + " has no image");
      }
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }
}
