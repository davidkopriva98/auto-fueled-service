package si.davidkopriva.autofueledservice.tyre.tyre;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import si.davidkopriva.autofueledservice.exception.ResourceNotFoundException;
import si.davidkopriva.autofueledservice.tyre.tyre.entity.TyreDto;
import si.davidkopriva.autofueledservice.tyre.tyre.entity.TyreEntity;
import si.davidkopriva.autofueledservice.tyre.tyre.entity.TyresResponseDto;

@Service("simpleTyre")
public class TyreService {

  protected final TyreRepository tyreRepository;

  @Autowired
  public TyreService(TyreRepository tyreRepository) {
    this.tyreRepository = tyreRepository;
  }

  public TyreDto getTyre(long tyreId) throws ResourceNotFoundException {
    return new TyreDto(getTyreEntity(tyreId));
  }

  public TyreEntity getTyreEntity(long tyreId) throws ResourceNotFoundException {
    return tyreRepository
        .findById(tyreId)
        .orElseThrow(() -> new ResourceNotFoundException("Tyre not found"));
  }

  public TyresResponseDto getAllTyres(long vehicleId) {
    List<TyreDto> retired =
        tyreRepository.findByVehicleIdAndRetiredTrue(vehicleId).stream().map(TyreDto::new).toList();
    List<TyreDto> active =
        tyreRepository.findByVehicleIdAndRetiredFalse(vehicleId).stream()
            .map(TyreDto::new)
            .toList();
    return new TyresResponseDto(active, retired);
  }

  public TyreDto saveNewTyre(long vehicleId, TyreDto tyreDto) {
    tyreDto.setVehicleId(vehicleId);
    TyreEntity tyreEntity = tyreRepository.save(new TyreEntity(tyreDto));
    return new TyreDto(tyreEntity);
  }

  public TyreDto updateTyre(long vehicleId, long tyreId, TyreDto tyreDto) {
    tyreDto.setVehicleId(vehicleId);
    tyreDto.setId(tyreId);

    TyreEntity tyreEntity = new TyreEntity(tyreDto);

    TyreEntity updated = tyreRepository.save(tyreEntity);
    return new TyreDto(updated);
  }

  public TyreDto patchTyre(long tyreId, Map<String, Object> updates)
      throws ResourceNotFoundException {

    TyreEntity tyre = getTyreEntity(tyreId);

    updates.forEach(
        (key, value) -> {
          switch (key) {
            case "make":
              tyre.setMake((String) value);
              break;
            case "model":
              tyre.setModel((String) value);
              break;
            case "size":
              tyre.setSize((String) value);
              break;
            case "distanceDriven":
              tyre.setDistanceDriven(tyre.getDistanceDriven() + (Integer) value);
              break;
            case "description":
              tyre.setDescription((String) value);
              break;
            case "position":
              tyre.setPosition((String) value);
              break;
            case "onVehicle":
              tyre.setOnVehicle((Boolean) value);
              break;
            case "type":
              tyre.setType((String) value);
              break;
            case "retired":
              tyre.setRetired((Boolean) value);
              break;
            case "createdBy":
              tyre.setCreatedBy((String) value);
              break;
            case "modifiedBy":
              tyre.setModifiedBy((String) value);
              break;
          }
        });

    return new TyreDto(tyreRepository.save(tyre));
  }

  public TyreDto updateTyreDistanceDriven(TyreEntity tyre, int distanceDriven)
      throws ResourceNotFoundException {
    tyre.setDistanceDriven(tyre.getDistanceDriven() + distanceDriven);
    TyreEntity updated = tyreRepository.save(tyre);
    return new TyreDto(updated);
  }
}
