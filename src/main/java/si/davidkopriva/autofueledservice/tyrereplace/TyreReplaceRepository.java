package si.davidkopriva.autofueledservice.tyrereplace;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import si.davidkopriva.autofueledservice.tyrereplace.entity.TyreReplaceEntity;

@Repository
public interface TyreReplaceRepository extends JpaRepository<TyreReplaceEntity, Long> {

    List<TyreReplaceEntity> findByVehicleId(long vehicleId);

}
