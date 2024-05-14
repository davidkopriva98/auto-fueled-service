package si.davidkopriva.autofueledservice.stop.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.common.MetaDataDto;
import si.davidkopriva.autofueledservice.petrolstation.entity.PetrolStationDto;

@Getter
@Setter
@NoArgsConstructor
@JsonInclude(Include.NON_NULL)
public class StopDto extends MetaDataDto {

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
