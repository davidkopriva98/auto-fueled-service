package si.davidkopriva.autofueledservice.savedroute;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import si.davidkopriva.autofueledservice.savedroute.entity.SavedRouteEntity;

@Repository
public interface SavedRouteRepository extends JpaRepository<SavedRouteEntity, Long> {}
