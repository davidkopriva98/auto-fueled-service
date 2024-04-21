package si.davidkopriva.autofueledservice.tyre.change;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import si.davidkopriva.autofueledservice.exception.ResourceNotFoundException;
import si.davidkopriva.autofueledservice.tyre.change.entity.TyreChangeDto;
import si.davidkopriva.autofueledservice.tyre.change.entity.TyreChangeEntity;
import si.davidkopriva.autofueledservice.tyre.changedetails.TyreChangeDetailRepository;
import si.davidkopriva.autofueledservice.tyre.changedetails.TyreChangeDetailService;
import si.davidkopriva.autofueledservice.tyre.changedetails.entity.TyreChangeDetailDto;
import si.davidkopriva.autofueledservice.tyre.changedetails.entity.TyreChangeDetailEntity;
import si.davidkopriva.autofueledservice.tyre.tyre.TyreService;
import si.davidkopriva.autofueledservice.tyre.tyre.entity.TyreDto;

@Service("advancedTyreChange")
public class AdvancedTyreChangeService extends SimpleTyreChangeService {

  private final TyreService tyreService;
  private final TyreChangeDetailService tyreChangeDetailService;
  private final TyreChangeDetailRepository tyreChangeDetailRepository;

  @Autowired
  public AdvancedTyreChangeService(
      TyreChangeRepository tyreChangeRepository,
      @Qualifier("simpleTyre") TyreService tyreService,
      @Qualifier("simpleTyreChangeDetail") TyreChangeDetailService tyreChangeDetailService,
      TyreChangeDetailRepository tyreChangeDetailRepository) {
    super(tyreChangeRepository);
    this.tyreService = tyreService;
    this.tyreChangeDetailService = tyreChangeDetailService;
    this.tyreChangeDetailRepository = tyreChangeDetailRepository;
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

  @Transactional
  public TyreChangeEntity updateTyreChange(TyreChangeDto tyreChangeDto)
      throws ResourceNotFoundException {

    TyreChangeEntity originalEntity =
        tyreChangeRepository.findById(tyreChangeDto.getId()).orElseThrow();
    List<Long> fromTyresInNew =
        tyreChangeDto.getTyreChangeDetails().stream()
            .map(tyreChangeDetailDto -> tyreChangeDetailDto.getFromTyre().getId())
            .toList();
    List<Long> toTyresInNew =
        tyreChangeDto.getTyreChangeDetails().stream()
            .map(tyreChangeDetailDto -> tyreChangeDetailDto.getToTyre().getId())
            .toList();

    // Revert changes to 'from' tyres
    for (Long tyreId : fromTyresInNew) {
      TyreDto tyre = tyreService.getTyre(tyreId);
      tyreService.patchTyre(
          tyreId, Map.of("distanceDriven", tyre.getDistanceDriven() - originalEntity.getOdo()));
    }

    // Revert changes to 'to' tyres
    for (Long tyreId : toTyresInNew) {
      tyreService.patchTyre(tyreId, Map.of("onVehicle", false));
    }

    // Remove old tyre change details
    originalEntity
        .getTyreChangeDetails()
        .forEach(
            tyreChangeDetailEntity ->
                tyreChangeDetailRepository.deleteById(tyreChangeDetailEntity.getId()));

    // Save updated tyre change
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
