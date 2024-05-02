package si.davidkopriva.autofueledservice.costs.costtype;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import si.davidkopriva.autofueledservice.costs.entity.CostTypeEntity;

@Repository
public interface CostTypeRepository extends JpaRepository<CostTypeEntity, Long> {}
