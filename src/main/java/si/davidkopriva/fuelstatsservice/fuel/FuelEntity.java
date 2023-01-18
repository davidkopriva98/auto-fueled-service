package si.davidkopriva.fuelstatsservice.fuel;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.fuelstatsservice.vehicles.VehicleEntity;

import java.time.OffsetDateTime;

@Entity
@Table(name = "fuel")
@Getter
@Setter
@NoArgsConstructor
public class FuelEntity {

  @Id @GeneratedValue private long id;

  @Column(nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
  private OffsetDateTime date;

  @ManyToOne
  @JoinColumn(name = "vehice_id")
  private VehicleEntity vehicle;

  @Column(name = "start_km")
  private Integer startKilometres;

  @Column(name = "end_km")
  private Integer endKilometres;

  @Column private Integer tripKilometres;

  @Column(nullable = false)
  private long litres;

  @Column(name = "price_per_litre")
  private Long pricePerLitre;

  @Column(name = "city_driving")
  private Boolean cityDriving;

  @Column(name = "rural_driving")
  private Boolean ruralDriving;

  @Column(name = "motorway_driving")
  private Boolean motorwayDriving;

  @Column(name = "stuck_in_queues")
  private Boolean stuckInQueues;

  @Column(name = "eco_driving")
  private Boolean ecoDriving;

  @Column(name = "spirited_driving")
  private Boolean spiritedDriving;

  @Column private Long consumption;

  @Column private String location;

  @Column private String description;

  @Column(name = "total_price")
  private Long totalPrice;

  @ManyToOne
  @JoinColumn(name = "connected_to")
  private FuelEntity connectedTo;
}
