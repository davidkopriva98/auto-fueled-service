package si.davidkopriva.fuelstatsservice.fuel.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.postgresql.geometric.PGpoint;
import si.davidkopriva.fuelstatsservice.vehicles.entity.VehicleEntity;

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
  private Double pricePerLitre;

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

  @Column(name = "normal_driving")
  private Boolean normalDriving;

  @Column private Double consumption;

  @Column private String location;

  @Column(name = "lat_lon")
  private PGpoint latLon;

  @Column private String description;

  @Column(name = "total_price")
  private Double totalPrice;

  @Column(name = "first_fuel")
  @ColumnDefault("false")
  private boolean firstFuel;

  @ManyToOne
  @JoinColumn(name = "connected_to")
  private FuelEntity connectedTo;
}
