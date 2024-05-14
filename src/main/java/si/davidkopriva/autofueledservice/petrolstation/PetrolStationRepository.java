package si.davidkopriva.autofueledservice.petrolstation;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import si.davidkopriva.autofueledservice.petrolstation.entity.PetrolStationEntity;

@Repository
public interface PetrolStationRepository extends JpaRepository<PetrolStationEntity, Long> {
  List<PetrolStationEntity> findByImageIsNotNull();
}
