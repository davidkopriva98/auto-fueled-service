package si.davidkopriva.autofueledservice.severity.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.vehicles.entity.VehicleEntity;

@Entity
@Table(name = "severity")
@Getter
@Setter
@NoArgsConstructor
public class SeverityEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column private Double max;

  @Column private Double min;

  @Column(nullable = false)
  private String hex;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "vehicle_id")
  private VehicleEntity vehicle;

  public SeverityEntity(SeverityDto severityDto) {
      if (severityDto.getId() != null) {
          this.id = severityDto.getId();
      }
      this.max = severityDto.getMax();
      this.min = severityDto.getMin();
      this.hex = severityDto.getHex();
      VehicleEntity vehicleEntity = new VehicleEntity();
      vehicleEntity.setId(severityDto.getVehicleId());
      this.vehicle = vehicleEntity;
  }
}
