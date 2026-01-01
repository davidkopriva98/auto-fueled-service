package si.davidkopriva.autofueledservice.trip;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import si.davidkopriva.autofueledservice.trip.entity.RouteEntity;

@Repository
public interface RoutesRepository extends JpaRepository<RouteEntity, Long> {

  List<RouteEntity> findAllByTemporaryIsFalseOrderByNameAsc();

  List<RouteEntity> findAllByStartIsOrFinishIsAndTemporaryIsFalseOrderByNameAsc(
      String start, String finish);

  @Query("SELECT te1.finish FROM RouteEntity te1 UNION ALL SELECT te.start FROM RouteEntity te")
  List<String> getLocations();
}
