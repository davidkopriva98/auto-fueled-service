package si.davidkopriva.autofueledservice.tyre.change;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import si.davidkopriva.autofueledservice.tyre.change.entity.TyreChangeEntity;

@Repository
public interface TyreChangeRepository extends JpaRepository<TyreChangeEntity, Long> {

  List<TyreChangeEntity> findByVehicleIdOrderByDateDesc(long vehicleId);

  @Query(
      "SELECT tc FROM TyreChangeEntity tc "
          + "JOIN TyreChangeDetailEntity ts ON tc.id = ts.tyreChange.id "
          + "WHERE ts.toTyre.id = :tyreId "
          + "ORDER BY tc.odo DESC "
          + "LIMIT 1")
  TyreChangeEntity findTyreChangeWithHighestKilometresForTyreId(Long tyreId);
}
