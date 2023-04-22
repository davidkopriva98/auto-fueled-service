package si.davidkopriva.autofueledservice.tyre;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import si.davidkopriva.autofueledservice.tyre.entity.TyreEntity;

@Repository
public interface TyreRepository extends JpaRepository<TyreEntity, Long> {

    List<TyreEntity> findByVehicleId(long vehicleId);

}
