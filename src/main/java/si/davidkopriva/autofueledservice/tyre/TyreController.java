package si.davidkopriva.autofueledservice.tyre;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import si.davidkopriva.autofueledservice.exception.ResourceNotFoundException;
import si.davidkopriva.autofueledservice.tyre.entity.TyreDto;
import si.davidkopriva.autofueledservice.tyre.entity.TyreEntity;
import si.davidkopriva.autofueledservice.tyre.entity.TyresResponseDto;

import java.util.List;

@RestController
@RequestMapping("/api/vehicle/{vehicleId}/tyre")
public class TyreController {

    private final TyreRepository tyreRepository;

    @Autowired
    public TyreController(TyreRepository tyreRepository) {
        this.tyreRepository = tyreRepository;
    }

    @GetMapping("/{tyreId}")
    public TyreDto getTyre(@PathVariable long vehicleId, @PathVariable long tyreId) throws ResourceNotFoundException {
        TyreEntity tyreEntity =
                tyreRepository
                        .findById(tyreId)
                        .orElseThrow(() -> new ResourceNotFoundException("Tyre not found"));
        return new TyreDto(tyreEntity);
    }

    @GetMapping()
    public TyresResponseDto getAllTyres(@PathVariable long vehicleId) {
        List<TyreDto> retired = tyreRepository.findByVehicleIdAndRetiredTrue(vehicleId).stream().map(TyreDto::new).toList();
        List<TyreDto> active = tyreRepository.findByVehicleIdAndRetiredFalse(vehicleId).stream().map(TyreDto::new).toList();
        return new TyresResponseDto(active, retired);
    }

    @PostMapping()
    public TyreDto saveNewTyre(@PathVariable long vehicleId, @RequestBody TyreDto tyreDto) {
        tyreDto.setVehicleId(vehicleId);
        TyreEntity tyreEntity = tyreRepository.save(new TyreEntity(tyreDto));
        return new TyreDto(tyreEntity);
    }

    @PutMapping("/{tyreId}")
    public TyreDto updateTyre(@PathVariable long vehicleId, @PathVariable long tyreId, @RequestBody TyreDto tyreDto) {
        tyreDto.setVehicleId(vehicleId);
        tyreDto.setId(tyreId);

        TyreEntity tyreEntity = new TyreEntity(tyreDto);

        TyreEntity updated = tyreRepository.save(tyreEntity);
        return new TyreDto(updated);
    }

    @PatchMapping("/{tyreId}")
    public TyreDto updateTyreDistanceDriven(@PathVariable long vehicleId, @PathVariable long tyreId, @RequestParam int distanceDriven) throws ResourceNotFoundException {
        TyreEntity tyre = tyreRepository
                .findById(tyreId)
                .orElseThrow(() -> new ResourceNotFoundException("Tyre not found"));
        tyre.setDistanceDriven(tyre.getDistanceDriven() + distanceDriven);
        TyreEntity updated = tyreRepository.save(tyre);
        return new TyreDto(updated);
    }
}
