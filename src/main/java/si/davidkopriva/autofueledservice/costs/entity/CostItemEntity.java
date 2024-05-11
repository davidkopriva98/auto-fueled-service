package si.davidkopriva.autofueledservice.costs.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.costs.costitem.entity.CostItemDto;

@Entity
@Table(name = "cost_item")
@Getter
@Setter
@NoArgsConstructor
public class CostItemEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String name;

  @Column(nullable = false)
  private Double quantity;

  @Column private Double price;

  @Column(name = "sum_price")
  private Double sumPrice;

  @Column private String description;

  @ManyToOne
  @JoinColumn(name = "cost_id")
  private CostEntity partOfCost;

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

  public CostItemEntity(CostEntity costEntity, CostItemDto costItemDto) {
    this.partOfCost = costEntity;
    this.id = costItemDto.id();
    this.name = costItemDto.name();
    this.quantity = costItemDto.quantity();
    this.price = costItemDto.price();
    this.sumPrice = costItemDto.sumPrice();
    this.description = costItemDto.description();
  }
}
