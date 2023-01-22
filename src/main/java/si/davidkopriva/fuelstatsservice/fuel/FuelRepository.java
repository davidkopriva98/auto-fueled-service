package si.davidkopriva.fuelstatsservice.fuel;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import si.davidkopriva.fuelstatsservice.fuel.entity.FuelEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface FuelRepository extends JpaRepository<FuelEntity, Long> {

  List<FuelEntity> findByVehicleId(long vehicleId);

  Optional<FuelEntity> findTopFuelEntityByVehicleIdOrderByEndKilometresDesc(long vehicleId);
}
