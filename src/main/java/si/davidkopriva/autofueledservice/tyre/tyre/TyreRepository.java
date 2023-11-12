package si.davidkopriva.autofueledservice.tyre.tyre;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import si.davidkopriva.autofueledservice.tyre.tyre.entity.TyreEntity;

import java.util.List;

@Repository
public interface TyreRepository extends JpaRepository<TyreEntity, Long> {

  List<TyreEntity> findByVehicleId(long vehicleId);

  List<TyreEntity> findByVehicleIdAndRetiredTrue(long vehicleId);

  List<TyreEntity> findByVehicleIdAndRetiredFalse(long vehicleId);
}
