package si.davidkopriva.autofueledservice.severity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import si.davidkopriva.autofueledservice.severity.entity.SeverityEntity;

import java.util.List;

@Repository
public interface SeverityRepository extends JpaRepository<SeverityEntity, Long> {

  List<SeverityEntity> findByVehicleIdOrderByMax(long vehicleId);
}
