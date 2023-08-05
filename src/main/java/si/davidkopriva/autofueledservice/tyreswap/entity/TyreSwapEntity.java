package si.davidkopriva.autofueledservice.tyreswap.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.tyre.entity.TyreEntity;
import si.davidkopriva.autofueledservice.tyrechange.entity.TyreChangeEntity;

@Entity
@Table(name = "tyre_swap")
@Getter
@Setter
@NoArgsConstructor
public class TyreSwapEntity {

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

    public TyreSwapEntity(TyreSwapDto tyreSwapDto) {
        if (tyreSwapDto.getId() != null) {
            this.id = tyreSwapDto.getId();
        }
        this.fromTyre = new TyreEntity();
        this.fromTyre.setId(tyreSwapDto.getFromTyre().getId());
        this.toTyre = new TyreEntity();
        this.toTyre.setId(tyreSwapDto.getToTyre().getId());
    }
}
