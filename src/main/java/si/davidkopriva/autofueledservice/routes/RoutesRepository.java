package si.davidkopriva.autofueledservice.routes;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import si.davidkopriva.autofueledservice.routes.entity.RouteEntity;

@Repository
public interface RoutesRepository extends JpaRepository<RouteEntity, Long> {

  List<RouteEntity> findAllByTemporaryIsFalseOrderByStartLocationNameAsc();

  List<RouteEntity> findAllByStartLocationNameIsOrEndLocationNameIsAndTemporaryIsFalseOrderByStartLocationNameAsc(
      String start, String finish);

  @Query("SELECT te1.endLocationName FROM RouteEntity te1 WHERE te1.temporary IS FALSE UNION ALL SELECT te.startLocationName FROM RouteEntity te WHERE te.temporary IS FALSE")
  List<String> getLocations();
}
