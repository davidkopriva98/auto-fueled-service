package si.davidkopriva.fuelstatsservice.stop;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import si.davidkopriva.fuelstatsservice.stop.entity.StopEntity;

import java.util.List;

@Repository
public interface StopRepository extends JpaRepository<StopEntity, Long> {

    List<StopEntity> findAllByVehicleIdAndPartOfConsumptionId(long vehicleId, Long partOfConsumption);

    List<StopEntity> findAllByPartOfConsumptionId(Long partOfConsumption);
}
