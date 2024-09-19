package si.davidkopriva.autofueledservice.consumption.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import si.davidkopriva.autofueledservice.stop.entity.StopEntity;
import si.davidkopriva.autofueledservice.vehicles.entity.VehicleEntity;

@Entity
@Table(name = "consumption")
@Getter
@Setter
@NoArgsConstructor
public class ConsumptionEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
  private OffsetDateTime date;

  @ManyToOne
  @JoinColumn(name = "vehicle_id")
  private VehicleEntity vehicle;

  @Column(name = "start_km")
  private Integer startKilometres;

  @Column(name = "end_km")
  private Integer endKilometres;

  @Column private Integer tripKilometres;

  @Column(nullable = false, name = "sum_litres")
  private double sumLitres;

  @Column(name = "city_driving")
  private Integer cityDriving;

  @Column(name = "rural_driving")
  private Integer ruralDriving;

  @Column(name = "motorway_driving")
  private Integer motorwayDriving;

  @Column(name = "stuck_in_queues")
  private Boolean stuckInQueues;

  @Column(name = "eco_driving")
  private Boolean ecoDriving;

  @Column(name = "spirited_driving")
  private Boolean spiritedDriving;

  @Column(name = "normal_driving")
  private Boolean normalDriving;

  @Column(name = "roof_box")
  private Boolean roofBox;

  @Column private Double consumption;

  @Column private String description;

  @Column(name = "sum_total_price")
  private Double sumTotalPrice;

  @Column(name = "first_fuel")
  @ColumnDefault("false")
  private boolean firstFuel;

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

  @OneToMany(mappedBy = "partOfConsumption")
  @OrderBy("date DESC")
  private List<StopEntity> stopEntities;

  public ConsumptionEntity(ConsumptionDto consumptionDto) {
    if (consumptionDto.getId() != null) {
      this.id = consumptionDto.getId();
    }
    this.date = OffsetDateTime.parse(consumptionDto.getDate());
    VehicleEntity vehicleEntity = new VehicleEntity();
    vehicleEntity.setId(consumptionDto.getVehicleId());
    this.vehicle = vehicleEntity;
    this.startKilometres = consumptionDto.getStartKilometres();
    this.endKilometres = consumptionDto.getEndKilometres();
    this.tripKilometres = consumptionDto.getTripKilometres();
    this.sumLitres = consumptionDto.getSumLitres();
    this.cityDriving = consumptionDto.getCityDriving();
    this.ruralDriving = consumptionDto.getRuralDriving();
    this.motorwayDriving = consumptionDto.getMotorwayDriving();
    this.stuckInQueues = consumptionDto.getStuckInQueues();
    this.ecoDriving = consumptionDto.getEcoDriving();
    this.spiritedDriving = consumptionDto.getSpiritedDriving();
    this.normalDriving = consumptionDto.getNormalDriving();
    this.roofBox = consumptionDto.getRoofBox();
    this.consumption = consumptionDto.getConsumption();
    this.description = consumptionDto.getDescription();
    this.sumTotalPrice = consumptionDto.getSumTotalPrice();
    this.firstFuel = consumptionDto.isFirstFuel();

    this.modifiedBy = consumptionDto.getModifiedBy();
    this.createdBy = consumptionDto.getCreatedBy();
  }
}
