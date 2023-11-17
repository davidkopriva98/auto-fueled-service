package si.davidkopriva.autofueledservice.tyre.change;

import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import si.davidkopriva.autofueledservice.exception.ResourceNotFoundException;
import si.davidkopriva.autofueledservice.tyre.change.entity.TyreChangeDto;
import si.davidkopriva.autofueledservice.tyre.change.entity.TyreChangeEntity;
import si.davidkopriva.autofueledservice.tyre.changedetails.TyreChangeDetailService;
import si.davidkopriva.autofueledservice.tyre.changedetails.entity.TyreChangeDetailDto;
import si.davidkopriva.autofueledservice.tyre.changedetails.entity.TyreChangeDetailEntity;
import si.davidkopriva.autofueledservice.tyre.tyre.TyreService;

@Service("advancedTyreChange")
public class AdvancedTyreChangeService extends SimpleTyreChangeService {

  private final TyreService tyreService;
  private final TyreChangeDetailService tyreChangeDetailService;

  @Autowired
  public AdvancedTyreChangeService(
      TyreChangeRepository tyreChangeRepository,
      @Qualifier("simpleTyre") TyreService tyreService,
      @Qualifier("simpleTyreChangeDetail") TyreChangeDetailService tyreChangeDetailService) {
    super(tyreChangeRepository);
    this.tyreService = tyreService;
    this.tyreChangeDetailService = tyreChangeDetailService;
  }

  @Transactional
  public TyreChangeEntity createNewTyreChange(long vehicleId, TyreChangeDto tyreChangeDto)
      throws ResourceNotFoundException {
    tyreChangeDto.setVehicleId(vehicleId);

    TyreChangeEntity tyreChangeEntity =
        tyreChangeRepository.save(new TyreChangeEntity(tyreChangeDto));

    for (TyreChangeDetailDto tyreChangeDetailDto : tyreChangeDto.getTyreChangeDetails()) {
      TyreChangeEntity previousChange =
          tyreChangeRepository.findTyreChangeWithHighestKilometresForTyreId(
              tyreChangeDetailDto.getFromTyre().getId());
      int previousKilometres = 0;
      if (previousChange != null) {
        previousKilometres = previousChange.getOdo();
      }

      boolean toBeRetired = tyreChangeDetailDto.getFromTyre().isRetired();

      tyreService.patchTyre(
          tyreChangeDetailDto.getFromTyre().getId(),
          Map.ofEntries(
              Map.entry("onVehicle", false),
              Map.entry("modifiedBy", tyreChangeDto.getCreatedBy()),
              Map.entry("distanceDriven", tyreChangeDto.getOdo() - previousKilometres),
              Map.entry("retired", toBeRetired)));

      tyreService.patchTyre(
          tyreChangeDetailDto.getToTyre().getId(),
          Map.ofEntries(
              Map.entry("onVehicle", true), Map.entry("modifiedBy", tyreChangeDto.getCreatedBy())));
    }

    for (TyreChangeDetailDto tyreChangeDetailDto : tyreChangeDto.getTyreChangeDetails()) {
      TyreChangeDetailEntity tyreChangeDetailEntity =
          new TyreChangeDetailEntity(tyreChangeDetailDto);
      tyreChangeDetailEntity.setTyreChange(tyreChangeEntity);
      tyreChangeDetailService.saveNewTyreChangeDetail(tyreChangeDetailEntity);
    }

    return tyreChangeEntity;
  }
}
