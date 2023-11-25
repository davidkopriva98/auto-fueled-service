package si.davidkopriva.autofueledservice.tyre.tyre;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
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
        tyreRepository
            .findByVehicleIdAndRetiredTrueOrderByMakeAscModelAscPositionAsc(vehicleId)
            .stream()
            .map(TyreDto::new)
            .toList();

    List<TyreEntity> onVehicleTyres =
        tyreRepository
            .findByVehicleIdAndRetiredFalseAndOnVehicleTrueOrderByMakeAscModelAscPositionAsc(
                vehicleId);
    List<TyreEntity> offVehicleTyres =
        tyreRepository
            .findByVehicleIdAndRetiredFalseAndOnVehicleFalseOrderByMakeAscModelAscPositionAsc(
                vehicleId);

    List<TyreDto> active =
        Stream.concat(onVehicleTyres.stream(), offVehicleTyres.stream()).map(TyreDto::new).toList();
    return new TyresResponseDto(active, retired);
  }

  public List<TyreDto> saveNewTyre(long vehicleId, TyreDto tyreDto) {
    List<String> positions = Arrays.asList(tyreDto.getPosition().split(","));
    List<TyreDto> savedTyres = new ArrayList<>();

    tyreDto.setVehicleId(vehicleId);
    positions.forEach(
        position -> {
          tyreDto.setPosition(position);
          TyreEntity tyre = new TyreEntity(tyreDto);
          savedTyres.add(new TyreDto(tyreRepository.save(tyre)));
        });

    return savedTyres;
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
}
