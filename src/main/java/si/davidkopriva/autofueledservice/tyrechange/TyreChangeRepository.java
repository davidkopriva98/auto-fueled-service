package si.davidkopriva.autofueledservice.tyrechange;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import si.davidkopriva.autofueledservice.tyrechange.entity.TyreChangeEntity;

import java.util.List;

@Repository
public interface TyreChangeRepository extends JpaRepository<TyreChangeEntity, Long> {

    List<TyreChangeEntity> findByVehicleId(long vehicleId);

    @Query("SELECT tc FROM TyreChangeEntity tc " +
            "JOIN TyreSwapEntity ts ON tc.id = ts.tyreChange.id " +
            "WHERE ts.toTyre.id = :tyreId " +
            "ORDER BY tc.kilometres DESC")
    TyreChangeEntity findTyreChangeWithHighestKilometresForTyreId(Long tyreId);

}
