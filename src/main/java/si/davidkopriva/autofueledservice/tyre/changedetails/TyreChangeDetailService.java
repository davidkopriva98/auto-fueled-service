package si.davidkopriva.autofueledservice.tyre.changedetails;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import si.davidkopriva.autofueledservice.tyre.changedetails.entity.TyreChangeDetailEntity;

@Service("simpleTyreChangeDetail")
public class TyreChangeDetailService {

  private final TyreChangeDetailRepository tyreChangeDetailRepository;

  @Autowired
  public TyreChangeDetailService(TyreChangeDetailRepository tyreChangeDetailRepository) {
    this.tyreChangeDetailRepository = tyreChangeDetailRepository;
  }

  public TyreChangeDetailEntity saveNewTyreChangeDetail(
      TyreChangeDetailEntity tyreChangeDetailEntity) {
    return tyreChangeDetailRepository.save(tyreChangeDetailEntity);
  }
}
