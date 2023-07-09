package si.davidkopriva.autofueledservice.consumption;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import si.davidkopriva.autofueledservice.consumption.entity.ConsumptionEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConsumptionRepository extends JpaRepository<ConsumptionEntity, Long> {

    List<ConsumptionEntity> findByVehicleIdOrderByDateDesc(long vehicleId);

    List<ConsumptionEntity> findByVehicleId(long vehicleId, Pageable pageable);

    int countAllByVehicleId(long vehicleId);

    List<ConsumptionEntity> findByVehicleIdOrderByConsumptionDesc(long vehicleId);

    Optional<ConsumptionEntity> findTopConsumptionEntityByVehicleIdOrderByEndKilometresDesc(
            long vehicleId);
}
