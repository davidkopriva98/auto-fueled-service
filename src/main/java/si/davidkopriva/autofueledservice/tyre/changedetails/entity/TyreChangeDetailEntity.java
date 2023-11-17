package si.davidkopriva.autofueledservice.tyre.changedetails.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.tyre.change.entity.TyreChangeEntity;
import si.davidkopriva.autofueledservice.tyre.tyre.entity.TyreEntity;

@Entity
@Table(name = "tyre_change_details")
@Getter
@Setter
@NoArgsConstructor
public class TyreChangeDetailEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @JoinColumn(name = "tyre_change_id")
  private TyreChangeEntity tyreChange;

  @ManyToOne
  @JoinColumn(name = "from_tyre_id")
  private TyreEntity fromTyre;

  @ManyToOne
  @JoinColumn(name = "to_tyre_id")
  private TyreEntity toTyre;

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

  public TyreChangeDetailEntity(TyreChangeDetailDto tyreChangeDetailDto) {
    if (tyreChangeDetailDto.getId() != null) {
      this.id = tyreChangeDetailDto.getId();
    }
    this.fromTyre = new TyreEntity();
    this.fromTyre.setId(tyreChangeDetailDto.getFromTyre().getId());
    this.toTyre = new TyreEntity();
    this.toTyre.setId(tyreChangeDetailDto.getToTyre().getId());
  }
}
