package si.davidkopriva.autofueledservice.stop.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.postgresql.geometric.PGpoint;
import si.davidkopriva.autofueledservice.consumption.entity.ConsumptionEntity;
import si.davidkopriva.autofueledservice.petrolstation.entity.PetrolStationEntity;
import si.davidkopriva.autofueledservice.vehicles.entity.VehicleEntity;

import java.time.OffsetDateTime;

@Entity
@Table(name = "stop")
@Getter
@Setter
@NoArgsConstructor
public class StopEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
  private OffsetDateTime date;

  @ManyToOne
  @JoinColumn(name = "vehicle_id")
  private VehicleEntity vehicle;

  @Column(nullable = false)
  private double litres;

  @Column(name = "price_per_litre")
  private Double pricePerLitre;

  @Column(name = "total_price")
  private Double totalPrice;

  @Column private String location;

  @Column(name = "lat_lon")
  private PGpoint latLon;

  @ManyToOne
  @JoinColumn(name = "part_of_consumption")
  private ConsumptionEntity partOfConsumption;

  @ManyToOne
  @JoinColumn(name = "petrol_station")
  private PetrolStationEntity petrolStation;

  @Column(name = "country_code")
  private String countryCode;

  @Column(name = "created_by")
  private String createdBy;

  @Column(name = "modified_by")
  private String modifiedBy;

  @Column(
      columnDefinition = "TIMESTAMP WITH TIME ZONE",
      name = "created_at",
      insertable = false,
      updatable = false)
  private OffsetDateTime createdAt;

  @Column(
      columnDefinition = "TIMESTAMP WITH TIME ZONE",
      name = "modified_at",
      insertable = false,
      updatable = false)
  private OffsetDateTime modifiedAt;

  public StopEntity(StopDto stopDto) {
    this.id = stopDto.getId();
    this.date = OffsetDateTime.parse(stopDto.getDate());

    VehicleEntity vehicle = new VehicleEntity();
    vehicle.setId(stopDto.getVehicleId());
    this.vehicle = vehicle;

    this.litres = stopDto.getLitres();
    this.pricePerLitre = stopDto.getPricePerLitre();
    this.totalPrice = stopDto.getTotalPrice();
    this.location = stopDto.getLocation();
    if (stopDto.getLatitude() != null && stopDto.getLongitude() != null) {
      this.latLon = new PGpoint(stopDto.getLatitude(), stopDto.getLongitude());
    }
    if (stopDto.getPartOfConsumptionId() != null) {
      ConsumptionEntity fuel = new ConsumptionEntity();
      fuel.setId(stopDto.getPartOfConsumptionId());
      this.partOfConsumption = fuel;
    }
    if (stopDto.getPetrolStationDto() != null) {
      PetrolStationEntity petrolStationEntity = new PetrolStationEntity();
      petrolStationEntity.setId(stopDto.getPetrolStationDto().getId());
      this.petrolStation = petrolStationEntity;
    }
    this.countryCode = stopDto.getCountryCode();

    this.modifiedBy = stopDto.getModifiedBy();
    this.createdBy = stopDto.getCreatedBy();
  }
}
