package si.davidkopriva.autofueledservice.tyre.changedetails;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import si.davidkopriva.autofueledservice.tyre.changedetails.entity.TyreChangeDetailsEntity;

@Service("simpleTyreChangeDetails")
public class TyreChangeDetailsService {

  private final TyreChangeDetailsRepository tyreChangeDetailsRepository;

  @Autowired
  public TyreChangeDetailsService(TyreChangeDetailsRepository tyreChangeDetailsRepository) {
    this.tyreChangeDetailsRepository = tyreChangeDetailsRepository;
  }

  public TyreChangeDetailsEntity saveNewTyreChangeDetail(
      TyreChangeDetailsEntity tyreChangeDetailsEntity) {
    return tyreChangeDetailsRepository.save(tyreChangeDetailsEntity);
  }
}
