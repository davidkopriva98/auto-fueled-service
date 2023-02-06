package si.davidkopriva.autofueledservice.stop.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.petrolstation.entity.PetrolStationDto;

@Getter
@Setter
@NoArgsConstructor
public class StopDto {

  private long id;
  private String date;
  private long vehicleId;
  private double litres;
  private Double pricePerLitre;
  private Double totalPrice;
  private String location;
  private Double latitude;
  private Double longitude;
  private Long partOfConsumptionId;
  private PetrolStationDto petrolStationDto;
  private String countryCode;

  private String createdBy;
  private String modifiedBy;
  private String createdAt;
  private String modifiedAt;

  public StopDto(StopEntity stopEntity) {
    this.id = stopEntity.getId();
    this.date = stopEntity.getDate().toString();
    this.vehicleId = stopEntity.getVehicle().getId();
    this.litres = stopEntity.getLitres();
    this.pricePerLitre = stopEntity.getPricePerLitre();
    this.totalPrice = stopEntity.getTotalPrice();
    this.location = stopEntity.getLocation();
    if (stopEntity.getLatLon() != null) {
      this.latitude = stopEntity.getLatLon().x;
      this.longitude = stopEntity.getLatLon().y;
    }
    if (stopEntity.getPartOfConsumption() != null) {
      this.partOfConsumptionId = stopEntity.getPartOfConsumption().getId();
    }
    if (stopEntity.getPetrolStation() != null) {
      this.petrolStationDto = new PetrolStationDto(stopEntity.getPetrolStation());
    }
    this.countryCode = stopEntity.getCountryCode();

    this.modifiedBy = stopEntity.getModifiedBy();
    this.createdBy = stopEntity.getCreatedBy();

    if (stopEntity.getModifiedAt() != null) {
      this.modifiedAt = stopEntity.getModifiedAt().toString();
    }
    if (stopEntity.getCreatedAt() != null) {
      this.createdAt = stopEntity.getCreatedAt().toString();
    }
  }
}
