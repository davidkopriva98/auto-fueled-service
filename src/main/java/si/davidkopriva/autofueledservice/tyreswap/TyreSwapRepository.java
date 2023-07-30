package si.davidkopriva.autofueledservice.tyreswap;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import si.davidkopriva.autofueledservice.tyreswap.entity.TyreSwapEntity;

@Repository
public interface TyreSwapRepository extends JpaRepository<TyreSwapEntity, Long> {
}
