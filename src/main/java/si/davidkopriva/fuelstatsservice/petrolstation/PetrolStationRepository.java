package si.davidkopriva.fuelstatsservice.petrolstation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import si.davidkopriva.fuelstatsservice.petrolstation.entity.PetrolStationEntity;

@Repository
public interface PetrolStationRepository extends JpaRepository<PetrolStationEntity, Long> {}
