package si.davidkopriva.autofueledservice.costs.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.postgresql.geometric.PGpoint;
import si.davidkopriva.autofueledservice.costs.cost.entity.CostEntityDto;
import si.davidkopriva.autofueledservice.vehicles.entity.VehicleEntity;

@Entity
@Table(name = "cost")
@Getter
@Setter
@NoArgsConstructor
public class CostEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String name;

  @Column private String location;

  @Column(name = "lat_lon")
  private PGpoint latLon;

  @Column(nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
  private OffsetDateTime date;

  @Column private String description;

  @ManyToOne
  @JoinColumn(name = "vehicle_id")
  private VehicleEntity vehicle;

  @ManyToOne
  @JoinColumn(name = "cost_type_id")
  private CostTypeEntity costType;

  @Column(name = "sum_price")
  private Double sumPrice;

  @Column() private Integer odo;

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

  @Column(name = "refund_amount")
  private Double refundAmount;

  @Column(
      columnDefinition = "TIMESTAMP WITH TIME ZONE",
      name = "refund_date",
      insertable = false,
      updatable = false)
  private OffsetDateTime refundDate;

  @OneToMany(mappedBy = "partOfCost")
  @OrderBy("name DESC")
  private List<CostItemEntity> costItems;

  @OneToMany(mappedBy = "partOfCost")
  @OrderBy("name DESC")
  private List<CostServiceItemEntity> costServiceItems;

  public CostEntity(long vehicleId, CostEntityDto costEntityDto) {
    VehicleEntity vehicleEntity = new VehicleEntity();
    vehicleEntity.setId(vehicleId);
    this.vehicle = vehicleEntity;
    this.id = costEntityDto.id();
    this.name = costEntityDto.name();
    this.location = costEntityDto.location();
    if (costEntityDto.latitude() != null && costEntityDto.longitude() != null) {
      this.latLon = new PGpoint(costEntityDto.latitude(), costEntityDto.longitude());
    }
    this.date = costEntityDto.date();
    this.description = costEntityDto.description();
    this.costType = costEntityDto.costType();
    this.sumPrice = costEntityDto.sumPrice();
    this.odo = costEntityDto.odo();

    this.modifiedBy = costEntityDto.modifiedBy();
    this.createdBy = costEntityDto.createdBy();

    this.refundAmount = costEntityDto.refundAmount();
    if (costEntityDto.refundDate() != null) {
      this.refundDate = OffsetDateTime.parse(costEntityDto.refundDate());
    }
  }
}
