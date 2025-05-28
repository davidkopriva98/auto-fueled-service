package si.davidkopriva.autofueledservice.trip;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import si.davidkopriva.autofueledservice.trip.entity.TripEntity;

@Repository
public interface TripRepository extends JpaRepository<TripEntity, Long> {

  List<TripEntity> findAllByTemporaryIsFalseOrderByNameAsc();

  List<TripEntity> findAllByStartIsOrFinishIsAndTemporaryIsFalseOrderByNameAsc(
      String start, String finish);

  @Query("SELECT te1.finish FROM TripEntity te1 UNION ALL SELECT te.start FROM TripEntity te")
  List<String> getLocations();
}
