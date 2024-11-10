package si.davidkopriva.autofueledservice.trip;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import si.davidkopriva.autofueledservice.trip.entity.TripEntity;

@Repository
public interface TripRepository extends JpaRepository<TripEntity, Long> {

  List<TripEntity> findAllByTemporaryIsFalseOrderByNameDesc();
}
