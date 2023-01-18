package si.davidkopriva.fuelstatsservice.fuel;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FuelRepository extends JpaRepository<FuelEntity, Long> {

  List<FuelEntity> findByVehicleId(long vehicleId);
}
