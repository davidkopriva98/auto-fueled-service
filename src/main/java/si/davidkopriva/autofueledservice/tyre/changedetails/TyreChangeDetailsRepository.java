package si.davidkopriva.autofueledservice.tyre.changedetails;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import si.davidkopriva.autofueledservice.tyre.changedetails.entity.TyreChangeDetailsEntity;

@Repository
public interface TyreChangeDetailsRepository extends JpaRepository<TyreChangeDetailsEntity, Long> {}
