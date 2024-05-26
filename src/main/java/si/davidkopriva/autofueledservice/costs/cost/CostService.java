package si.davidkopriva.autofueledservice.costs.cost;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import si.davidkopriva.autofueledservice.costs.cost.entity.CostEntityDto;
import si.davidkopriva.autofueledservice.costs.cost.entity.CostsResponseDto;
import si.davidkopriva.autofueledservice.costs.costitem.CostItemRepository;
import si.davidkopriva.autofueledservice.costs.costitem.entity.CostItemDto;
import si.davidkopriva.autofueledservice.costs.costserviceitem.CostServiceItemRepository;
import si.davidkopriva.autofueledservice.costs.costserviceitem.entity.CostServiceItemDto;
import si.davidkopriva.autofueledservice.costs.entity.CostEntity;
import si.davidkopriva.autofueledservice.costs.entity.CostItemEntity;
import si.davidkopriva.autofueledservice.costs.entity.CostServiceItemEntity;
import si.davidkopriva.autofueledservice.exception.ResourceNotFoundException;

@Service("costService")
public class CostService {

  private final CostRepository costRepository;
  private final CostItemRepository costItemRepository;
  private final CostServiceItemRepository costServiceItemRepository;

  @Autowired
  public CostService(
      CostRepository costRepository,
      CostItemRepository costItemRepository,
      CostServiceItemRepository costServiceItemRepository) {
    this.costRepository = costRepository;
    this.costItemRepository = costItemRepository;
    this.costServiceItemRepository = costServiceItemRepository;
  }

  public CostsResponseDto getAllCostsByVehicle(
      long vehicleId, String searchKey, Integer type, int page, int pageSize) {

    Sort sort = Sort.by("date");
    sort = sort.descending();
    Pageable pageable = PageRequest.of(page, pageSize, sort);

    List<CostEntityDto> costs = List.of();
    int currentCounts = 0;
    int costsCounts = costRepository.countCostEntitiesByVehicleId(vehicleId);

    if (!searchKey.isBlank() && type != null) {
      costs =
          costRepository
              .findCostEntitiesByVehicleIdAndNameContainsIgnoreCaseAndCostTypeIdEquals(
                  vehicleId, searchKey, type, pageable)
              .stream()
              .map(CostEntityDto::new)
              .toList();
      currentCounts =
          costRepository.countCostEntitiesByVehicleIdAndNameContainsIgnoreCaseAndCostTypeIdEquals(
              vehicleId, searchKey, type);
    } else if (!searchKey.isBlank()) {
      costs =
          costRepository
              .findCostEntitiesByVehicleIdAndNameContainsIgnoreCase(vehicleId, searchKey, pageable)
              .stream()
              .map(CostEntityDto::new)
              .toList();
      currentCounts =
          costRepository.countCostEntitiesByVehicleIdAndNameContainsIgnoreCase(
              vehicleId, searchKey);
    } else if (type != null) {
      costs =
          costRepository
              .findCostEntitiesByVehicleIdAndCostTypeIdEquals(vehicleId, type, pageable)
              .stream()
              .map(CostEntityDto::new)
              .toList();
      currentCounts =
          costRepository.countCostEntitiesByVehicleIdAndCostTypeIdEquals(vehicleId, type);
    } else {
      costs =
          costRepository.findCostEntitiesByVehicleId(vehicleId, pageable).stream()
              .map(CostEntityDto::new)
              .toList();
      currentCounts = costsCounts;
    }

    return new CostsResponseDto(costs, page, pageSize, currentCounts, costsCounts);
  }

  public CostEntityDto getCost(long costId) throws ResourceNotFoundException {
    CostEntity costEntity =
        this.costRepository
            .findById(costId)
            .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));
    return new CostEntityDto(costEntity);
  }

  @Transactional
  public CostEntityDto saveCost(long vehicleId, CostEntityDto costEntityDto) {
    List<CostItemDto> costItems = costEntityDto.costItems();
    List<CostServiceItemDto> costServiceItems = costEntityDto.costServiceItems();

    CostEntity costEntity = new CostEntity(vehicleId, costEntityDto);
    CostEntity savedCostEntity = costRepository.save(costEntity);
    List<CostItemEntity> savedCostItems = new ArrayList<>();
    List<CostServiceItemEntity> savedCostServiceItems = new ArrayList<>();

    if (costItems != null && !costItems.isEmpty()) {
      for (CostItemDto costItem : costItems) {
        CostItemEntity costItemEntity = new CostItemEntity(savedCostEntity, costItem);
        CostItemEntity savedCostItemEntity = costItemRepository.save(costItemEntity);
        savedCostItems.add(savedCostItemEntity);
      }
    }

    if (costServiceItems != null && !costServiceItems.isEmpty()) {
      for (CostServiceItemDto costServiceItem : costServiceItems) {
        CostServiceItemEntity costServiceItemEntity =
            new CostServiceItemEntity(savedCostEntity, costServiceItem);
        CostServiceItemEntity savedCostItemEntity =
            costServiceItemRepository.save(costServiceItemEntity);
        savedCostServiceItems.add(savedCostItemEntity);
      }
    }

    savedCostEntity.setCostItems(savedCostItems);
    savedCostEntity.setCostServiceItems(savedCostServiceItems);

    return new CostEntityDto(savedCostEntity);
  }

  @Transactional
  public CostEntityDto updateCost(long vehicleId, long costId, CostEntityDto costEntityDto) {
    List<CostItemDto> costItems = costEntityDto.costItems();
    List<CostServiceItemDto> costServiceItems = costEntityDto.costServiceItems();

    List<Long> costItemsId = costItems.stream().map(CostItemDto::id).toList();
    List<Long> costServiceItemsId = costServiceItems.stream().map(CostServiceItemDto::id).toList();

    CostEntity costEntity = new CostEntity(vehicleId, costEntityDto);
    costEntity.setId(costId);

    CostEntity updatedCostEntity = costRepository.save(costEntity);
    List<CostItemEntity> updatedCostItems = new ArrayList<>();

    List<CostItemEntity> originalCostItems = costItemRepository.findAllByPartOfCostId(costId);

    List<Long> removedOriginalCostItems =
        originalCostItems.stream()
            .map(CostItemEntity::getId)
            .filter(id -> !costItemsId.contains(id))
            .toList();

    removedOriginalCostItems.forEach(costItemRepository::deleteById);

    List<CostServiceItemEntity> updatedCostServiceItems = new ArrayList<>();

    List<CostServiceItemEntity> originalCostServiceItems =
        costServiceItemRepository.findAllByPartOfCostId(costId);

    List<Long> removedOriginalCostServiceItems =
        originalCostServiceItems.stream()
            .map(CostServiceItemEntity::getId)
            .filter(id -> !costServiceItemsId.contains(id))
            .toList();

    removedOriginalCostServiceItems.forEach(costServiceItemRepository::deleteById);

    if (!costItems.isEmpty()) {
      for (CostItemDto costItem : costItems) {
        CostItemEntity costItemEntity = new CostItemEntity(updatedCostEntity, costItem);
        CostItemEntity savedCostItemEntity = costItemRepository.save(costItemEntity);
        updatedCostItems.add(savedCostItemEntity);
      }
    }

    if (!costServiceItems.isEmpty()) {
      for (CostServiceItemDto costServiceItem : costServiceItems) {
        CostServiceItemEntity costServiceItemEntity =
            new CostServiceItemEntity(updatedCostEntity, costServiceItem);
        CostServiceItemEntity savedCostItemEntity =
            costServiceItemRepository.save(costServiceItemEntity);
        updatedCostServiceItems.add(savedCostItemEntity);
      }
    }

    updatedCostEntity.setCostItems(updatedCostItems);
    updatedCostEntity.setCostServiceItems(updatedCostServiceItems);

    return new CostEntityDto(updatedCostEntity);
  }

  public void deleteCost(long costId) {
    costRepository.deleteById(costId);
  }
}
