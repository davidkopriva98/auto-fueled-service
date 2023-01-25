package si.davidkopriva.fuelstatsservice.consumption;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import si.davidkopriva.fuelstatsservice.consumption.entity.ConsumptionEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConsumptionRepository extends JpaRepository<ConsumptionEntity, Long> {

  List<ConsumptionEntity> findByVehicleIdOrderByDateDesc(long vehicleId);

  Optional<ConsumptionEntity> findTopConsumptionEntityByVehicleIdOrderByEndKilometresDesc(
      long vehicleId);
}
