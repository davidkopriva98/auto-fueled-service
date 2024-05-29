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
import si.davidkopriva.autofueledservice.costs.costserviceitem.entity.CostServiceItemDto;

@Entity
@Table(name = "cost_service_item")
@Getter
@Setter
@NoArgsConstructor
public class CostServiceItemEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String type;

  @Column(nullable = false)
  private String name;

  @Column(nullable = false)
  private Double quantity;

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

  public CostServiceItemEntity(CostEntity costEntity, CostServiceItemDto costServiceItemDto) {
    this.partOfCost = costEntity;
    this.id = costServiceItemDto.id();
    this.name = costServiceItemDto.name();
    this.type = costServiceItemDto.type();
    this.quantity = costServiceItemDto.quantity();
    this.description = costServiceItemDto.description();
  }
}
