package si.davidkopriva.autofueledservice.costs.cost;

import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import si.davidkopriva.autofueledservice.costs.entity.CostEntity;

@Repository
public interface CostRepository extends JpaRepository<CostEntity, Long> {

  List<CostEntity> findCostEntitiesByVehicleId(long vehicleId);

  int countCostEntitiesByVehicleId(long vehicleId);

  List<CostEntity> findCostEntitiesByVehicleId(long vehicleId, Pageable pageable);

  int countCostEntitiesByVehicleIdAndNameContainsIgnoreCase(long vehicleId, String name);

  List<CostEntity> findCostEntitiesByVehicleIdAndNameContainsIgnoreCase(
      long vehicleId, String name, Pageable pageable);

  int countCostEntitiesByVehicleIdAndCostTypeIdEquals(long vehicleId, long costType);

  List<CostEntity> findCostEntitiesByVehicleIdAndCostTypeIdEquals(
      long vehicleId, long costType, Pageable pageable);

  List<CostEntity> findCostEntitiesByVehicleIdAndNameContainsIgnoreCaseAndCostTypeIdEquals(
      long vehicleId, String name, long costType, Pageable pageable);

  int countCostEntitiesByVehicleIdAndNameContainsIgnoreCaseAndCostTypeIdEquals(
      long vehicleId, String name, long costType);
}
