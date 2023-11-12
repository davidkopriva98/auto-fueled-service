package si.davidkopriva.autofueledservice.tyre.change;

import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import si.davidkopriva.autofueledservice.exception.ResourceNotFoundException;
import si.davidkopriva.autofueledservice.tyre.change.entity.TyreChangeDto;
import si.davidkopriva.autofueledservice.tyre.change.entity.TyreChangeEntity;
import si.davidkopriva.autofueledservice.tyre.changedetails.TyreChangeDetailsService;
import si.davidkopriva.autofueledservice.tyre.changedetails.entity.TyreChangeDetailsDto;
import si.davidkopriva.autofueledservice.tyre.changedetails.entity.TyreChangeDetailsEntity;
import si.davidkopriva.autofueledservice.tyre.tyre.TyreService;

@Service("advancedTyreChange")
public class AdvancedTyreChangeService extends SimpleTyreChangeService {

  private final TyreService tyreService;
  private final TyreChangeDetailsService tyreChangeDetailsService;

  @Autowired
  public AdvancedTyreChangeService(
      TyreChangeRepository tyreChangeRepository,
      @Qualifier("simpleTyre") TyreService tyreService,
      @Qualifier("simpleTyreChangeDetails") TyreChangeDetailsService tyreChangeDetailsService) {
    super(tyreChangeRepository);
    this.tyreService = tyreService;
    this.tyreChangeDetailsService = tyreChangeDetailsService;
  }

  @Transactional
  public TyreChangeEntity createNewTyreChange(long vehicleId, TyreChangeDto tyreChangeDto)
      throws ResourceNotFoundException {
    tyreChangeDto.setVehicleId(vehicleId);

    TyreChangeEntity tyreChangeEntity =
        tyreChangeRepository.save(new TyreChangeEntity(tyreChangeDto));

    for (TyreChangeDetailsDto tyreChangeDetailsDto : tyreChangeDto.getTyreChangeDetails()) {
      TyreChangeEntity previousChange =
          tyreChangeRepository.findTyreChangeWithHighestKilometresForTyreId(
              tyreChangeDetailsDto.getFromTyre().getId());
      int previousKilometres = 0;
      if (previousChange != null) {
        previousKilometres = previousChange.getOdo();
      }

      boolean toBeRetired = tyreChangeDetailsDto.getFromTyre().isRetired();

        tyreService.patchTyre(
          tyreChangeDetailsDto.getFromTyre().getId(),
          Map.ofEntries(
              Map.entry("onVehicle", false),
              Map.entry("modifiedBy", tyreChangeDto.getCreatedBy()),
              Map.entry("distanceDriven", tyreChangeDto.getOdo() - previousKilometres),
              Map.entry("retired", toBeRetired)));

      tyreService.patchTyre(
          tyreChangeDetailsDto.getToTyre().getId(),
          Map.ofEntries(
              Map.entry("onVehicle", true), Map.entry("modifiedBy", tyreChangeDto.getCreatedBy())));
    }

    for (TyreChangeDetailsDto tyreChangeDetailsDto : tyreChangeDto.getTyreChangeDetails()) {
      TyreChangeDetailsEntity tyreChangeDetailsEntity =
          new TyreChangeDetailsEntity(tyreChangeDetailsDto);
      tyreChangeDetailsEntity.setTyreChange(tyreChangeEntity);
      tyreChangeDetailsService.saveNewTyreChangeDetail(tyreChangeDetailsEntity);
    }

    return tyreChangeEntity;
  }
}
