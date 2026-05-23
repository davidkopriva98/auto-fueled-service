package si.davidkopriva.autofueledservice.vehicles;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import si.davidkopriva.autofueledservice.vehicles.entity.VehicleEntity;

@Repository
public interface VehicleRepository extends JpaRepository<VehicleEntity, Long> {
  List<VehicleEntity> findByArchivedFalse(Sort sort);
}
