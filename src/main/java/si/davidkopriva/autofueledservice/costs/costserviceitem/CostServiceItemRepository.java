package si.davidkopriva.autofueledservice.costs.costserviceitem;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import si.davidkopriva.autofueledservice.costs.entity.CostServiceItemEntity;

@Repository
public interface CostServiceItemRepository extends JpaRepository<CostServiceItemEntity, Long> {

  List<CostServiceItemEntity> findAllByPartOfCostId(long costId);
}
