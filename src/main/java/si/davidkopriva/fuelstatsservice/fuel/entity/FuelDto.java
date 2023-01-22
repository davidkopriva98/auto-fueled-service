package si.davidkopriva.fuelstatsservice.fuel.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.postgresql.geometric.PGpoint;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
public class FuelDto {

  private Long id;
  private String date;
  private Integer startKilometres;
  private Integer endKilometres;
  private Integer tripKilometres;
  private long litres;
  private Double pricePerLitre;
  private Boolean cityDriving;
  private Boolean ruralDriving;
  private Boolean motorwayDriving;
  private Boolean stuckInQueues;
  private Boolean ecoDriving;
  private Boolean spiritedDriving;
  private Boolean normalDriving;
  private Double consumption;
  private String location;
  private Double latitude;
  private Double longitude;
  private String description;
  private Double totalPrice;
  private boolean firstFuel;
  private FuelDto connectedTo;

  public FuelDto(FuelEntity fuelEntity) {
    this.id = fuelEntity.getId();
    this.date = fuelEntity.getDate().toString();
    this.startKilometres = fuelEntity.getStartKilometres();
    this.endKilometres = fuelEntity.getEndKilometres();
    this.tripKilometres = fuelEntity.getTripKilometres();
    this.litres = fuelEntity.getLitres();
    this.pricePerLitre = fuelEntity.getPricePerLitre();
    this.cityDriving = fuelEntity.getCityDriving();
    this.ruralDriving = fuelEntity.getRuralDriving();
    this.motorwayDriving = fuelEntity.getMotorwayDriving();
    this.stuckInQueues = fuelEntity.getStuckInQueues();
    this.ecoDriving = fuelEntity.getEcoDriving();
    this.spiritedDriving = fuelEntity.getSpiritedDriving();
    this.normalDriving = fuelEntity.getNormalDriving();
    this.consumption = fuelEntity.getConsumption();
    this.location = fuelEntity.getLocation();
    PGpoint point = fuelEntity.getLatLon();
    if (point != null) {
      this.latitude = point.x;
      this.longitude = point.y;
    }
    this.description = fuelEntity.getDescription();
    this.totalPrice = fuelEntity.getTotalPrice();
    this.firstFuel = fuelEntity.isFirstFuel();
    if (fuelEntity.getConnectedTo() != null) {
      this.connectedTo = new FuelDto(fuelEntity.getConnectedTo());
    }
  }

  public FuelEntity convertToFuelEntity() {
    FuelEntity fuelEntity = new FuelEntity();
    fuelEntity.setDate(OffsetDateTime.parse(this.date));
    fuelEntity.setStartKilometres(this.startKilometres);
    fuelEntity.setEndKilometres(this.endKilometres);
    fuelEntity.setTripKilometres(this.tripKilometres);
    fuelEntity.setLitres(this.litres);
    fuelEntity.setPricePerLitre(this.pricePerLitre);
    fuelEntity.setCityDriving(this.cityDriving);
    fuelEntity.setRuralDriving(this.ruralDriving);
    fuelEntity.setMotorwayDriving(this.motorwayDriving);
    fuelEntity.setStuckInQueues(this.stuckInQueues);
    fuelEntity.setEcoDriving(this.ecoDriving);
    fuelEntity.setSpiritedDriving(this.spiritedDriving);
    fuelEntity.setNormalDriving(this.normalDriving);
    fuelEntity.setConsumption(this.consumption);
    fuelEntity.setLocation(this.location);
    if (this.latitude != null && this.longitude != null) {
      fuelEntity.setLatLon(new PGpoint(this.latitude, this.longitude));
    }
    fuelEntity.setDescription(this.description);
    fuelEntity.setTotalPrice(this.totalPrice);
    fuelEntity.setFirstFuel(this.firstFuel);
    // TODO connected to
    return fuelEntity;
  }
}
