package si.davidkopriva.autofueledservice.tyrechange;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import si.davidkopriva.autofueledservice.exception.ResourceNotFoundException;
import si.davidkopriva.autofueledservice.tyre.TyreRepository;
import si.davidkopriva.autofueledservice.tyre.entity.TyreEntity;
import si.davidkopriva.autofueledservice.tyrechange.entity.TyreChangeDto;
import si.davidkopriva.autofueledservice.tyrechange.entity.TyreChangeEntity;
import si.davidkopriva.autofueledservice.tyreswap.TyreSwapRepository;
import si.davidkopriva.autofueledservice.tyreswap.entity.TyreSwapDto;
import si.davidkopriva.autofueledservice.tyreswap.entity.TyreSwapEntity;

import java.util.List;

@RestController
@RequestMapping("/api/vehicle/{vehicleId}/tyre-change")
public class TyreChangeController {

    private final TyreChangeRepository tyreChangeRepository;
    private final TyreRepository tyreRepository;
    private final TyreSwapRepository tyreSwapRepository;

    @Autowired
    public TyreChangeController(TyreChangeRepository tyreChangeRepository, TyreRepository tyreRepository, TyreSwapRepository tyreSwapRepository) {
        this.tyreChangeRepository = tyreChangeRepository;
        this.tyreRepository = tyreRepository;
        this.tyreSwapRepository = tyreSwapRepository;
    }

    @GetMapping("/{tyreChangeId}")
    public TyreChangeDto getTyreChange(@PathVariable long vehicleId, @PathVariable long tyreChangeId)
            throws ResourceNotFoundException {
        TyreChangeEntity tyreChangeEntity =
                tyreChangeRepository
                        .findById(tyreChangeId)
                        .orElseThrow(() -> new ResourceNotFoundException("Tyre change not found"));
        return new TyreChangeDto(tyreChangeEntity);
    }

    @GetMapping()
    public List<TyreChangeDto> getAllTyreChanges(@PathVariable long vehicleId) {
        return tyreChangeRepository.findByVehicleId(vehicleId).stream()
                .map(TyreChangeDto::new)
                .toList();
    }

    @PostMapping()
    public ResponseEntity<Long> saveNewTyreChange(@PathVariable long vehicleId, @RequestBody TyreChangeDto tyreChangeDto) throws ResourceNotFoundException {
        tyreChangeDto.setVehicleId(vehicleId);

        for (TyreSwapDto tyreSwapDto : tyreChangeDto.getTyreSwaps()) {
            TyreChangeEntity previous = tyreChangeRepository.findTyreChangeWithHighestKilometresForTyreId(tyreSwapDto.getFromTyre().getId());
            int previousKilometres = 0;
            if (previous != null) {
                previousKilometres = previous.getKilometres();
            }
            TyreEntity tyre = tyreRepository.findById(tyreSwapDto.getFromTyre().getId()).orElseThrow(() -> new ResourceNotFoundException("Tyre not found"));
            tyre.setDistanceDriven(tyre.getDistanceDriven() + (tyreChangeDto.getKilometres() - previousKilometres));
            tyreRepository.save(tyre);
        }

        TyreChangeEntity tyreChangeEntity =
                tyreChangeRepository.save(new TyreChangeEntity(tyreChangeDto));

        for (TyreSwapDto tyreSwapDto : tyreChangeDto.getTyreSwaps()) {
            TyreSwapEntity tyreSwapEntity = new TyreSwapEntity(tyreSwapDto);
            tyreSwapEntity.setTyreChange(tyreChangeEntity);
            tyreSwapRepository.save(tyreSwapEntity);
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(tyreChangeEntity.getId());
    }

    @PutMapping("/{tyreChangeId}")
    public ResponseEntity<Long> updateTyreChange(@PathVariable long vehicleId, @PathVariable long tyreChangeId, @RequestBody TyreChangeDto tyreChangeDto) {
        tyreChangeDto.setId(tyreChangeId);
        tyreChangeDto.setVehicleId(vehicleId);

        TyreChangeEntity tyreChangeEntity = new TyreChangeEntity(tyreChangeDto);

        TyreChangeEntity updated = tyreChangeRepository.save(tyreChangeEntity);
        return ResponseEntity.status(HttpStatus.OK).body(updated.getId());
    }
}
