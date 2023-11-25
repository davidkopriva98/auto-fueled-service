package si.davidkopriva.autofueledservice.tyre.change;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import si.davidkopriva.autofueledservice.exception.ResourceNotFoundException;
import si.davidkopriva.autofueledservice.tyre.change.entity.TyreChangeDto;
import si.davidkopriva.autofueledservice.tyre.change.entity.TyreChangeEntity;

@Service("simpleTyreChange")
public class SimpleTyreChangeService {

  protected final TyreChangeRepository tyreChangeRepository;

  @Autowired
  public SimpleTyreChangeService(TyreChangeRepository tyreChangeRepository) {
    this.tyreChangeRepository = tyreChangeRepository;
  }

  public TyreChangeDto getTyreChange(long tyreChangeId) throws ResourceNotFoundException {
    TyreChangeEntity tyreChangeEntity =
        tyreChangeRepository
            .findById(tyreChangeId)
            .orElseThrow(() -> new ResourceNotFoundException("Tyre change not found"));
    return new TyreChangeDto(tyreChangeEntity);
  }

  public List<TyreChangeDto> getAllTyreChanges(long vehicleId) {
    return tyreChangeRepository.findByVehicleIdOrderByDateDesc(vehicleId).stream()
        .map(TyreChangeDto::new)
        .toList();
  }
}
