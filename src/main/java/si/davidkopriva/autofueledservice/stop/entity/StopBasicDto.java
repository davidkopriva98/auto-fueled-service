package si.davidkopriva.autofueledservice.stop.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.petrolstation.entity.PetrolStationBasicDto;

@Getter
@Setter
@NoArgsConstructor
@JsonInclude(Include.NON_NULL)
public class StopBasicDto {

  private long id;
  private String date;
  private long vehicleId;
  private double litres;
  private Double pricePerLitre;
  private Double totalPrice;
  private Long partOfConsumptionId;
  private PetrolStationBasicDto petrolStationDto;
  private String countryCode;

  public StopBasicDto(StopEntity stopEntity) {
    this.id = stopEntity.getId();
    this.date = stopEntity.getDate().toString();
    this.vehicleId = stopEntity.getVehicle().getId();
    this.litres = stopEntity.getLitres();
    this.pricePerLitre = stopEntity.getPricePerLitre();
    this.totalPrice = stopEntity.getTotalPrice();

    if (stopEntity.getPartOfConsumption() != null) {
      this.partOfConsumptionId = stopEntity.getPartOfConsumption().getId();
    }
    if (stopEntity.getPetrolStation() != null) {
      this.petrolStationDto = new PetrolStationBasicDto(stopEntity.getPetrolStation());
    }
    this.countryCode = stopEntity.getCountryCode();
  }
}
