package si.davidkopriva.autofueledservice.costs.costitem;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import si.davidkopriva.autofueledservice.costs.entity.CostItemEntity;

@Repository
public interface CostItemRepository extends JpaRepository<CostItemEntity, Long> {

  List<CostItemEntity> findAllByPartOfCostId(long costId);
}
