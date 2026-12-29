package si.davidkopriva.autofueledservice.statistics;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import si.davidkopriva.autofueledservice.consumption.ConsumptionRepository;
import si.davidkopriva.autofueledservice.consumption.entity.ConsumptionEntity;
import si.davidkopriva.autofueledservice.costs.cost.CostRepository;
import si.davidkopriva.autofueledservice.costs.entity.CostEntity;
import si.davidkopriva.autofueledservice.statistics.entity.VehicleStatisticsDto;
import si.davidkopriva.autofueledservice.statistics.entity.VehicleStatisticsDto.ActiveTyreGroup;
import si.davidkopriva.autofueledservice.statistics.entity.VehicleStatisticsDto.ActivityStats;
import si.davidkopriva.autofueledservice.statistics.entity.VehicleStatisticsDto.CostCategoryStat;
import si.davidkopriva.autofueledservice.statistics.entity.VehicleStatisticsDto.CostStats;
import si.davidkopriva.autofueledservice.statistics.entity.VehicleStatisticsDto.CountryStat;
import si.davidkopriva.autofueledservice.statistics.entity.VehicleStatisticsDto.DrivingImpactStats;
import si.davidkopriva.autofueledservice.statistics.entity.VehicleStatisticsDto.FuelPriceStats;
import si.davidkopriva.autofueledservice.statistics.entity.VehicleStatisticsDto.FuelStats;
import si.davidkopriva.autofueledservice.statistics.entity.VehicleStatisticsDto.StationStat;
import si.davidkopriva.autofueledservice.stop.StopRepository;
import si.davidkopriva.autofueledservice.stop.entity.StopEntity;
import si.davidkopriva.autofueledservice.tyre.tyre.TyreRepository;
import si.davidkopriva.autofueledservice.tyre.tyre.entity.TyreEntity;

@Service
public class VehicleStatisticsService {

  private static final Pattern YEAR_PATTERN = Pattern.compile("^\\d{4}$");
  private static final double DAYS_PER_MONTH = 30.4375;
  private static final int RECENT_REFUEL_WINDOW = 5;
  private static final int TOP_STATIONS_LIMIT = 5;
  private static final Set<Integer> WINTER_MONTHS = Set.of(11, 12, 1, 2, 3);

  private final ConsumptionRepository consumptionRepository;
  private final StopRepository stopRepository;
  private final CostRepository costRepository;
  private final TyreRepository tyreRepository;

  @Autowired
  public VehicleStatisticsService(
      ConsumptionRepository consumptionRepository,
      StopRepository stopRepository,
      CostRepository costRepository,
      TyreRepository tyreRepository) {
    this.consumptionRepository = consumptionRepository;
    this.stopRepository = stopRepository;
    this.costRepository = costRepository;
    this.tyreRepository = tyreRepository;
  }

  public VehicleStatisticsDto getVehicleStatistics(long vehicleId, String rawPeriod) {
    return getVehicleStatistics(vehicleId, rawPeriod, OffsetDateTime.now());
  }

  VehicleStatisticsDto getVehicleStatistics(long vehicleId, String rawPeriod, OffsetDateTime now) {
    String period = normalizePeriod(rawPeriod);

    List<ConsumptionEntity> allConsumptions =
        consumptionRepository.findByVehicleIdOrderByDateDesc(vehicleId);
    List<StopEntity> allStops = stopRepository.findAllByVehicleId(vehicleId);
    List<CostEntity> allCosts = costRepository.findCostEntitiesByVehicleId(vehicleId);
    List<TyreEntity> mountedTyres =
        tyreRepository
            .findByVehicleIdAndRetiredFalseAndOnVehicleTrueOrderByMakeAscModelAscPositionAsc(
                vehicleId);

    List<Integer> availableYears = computeAvailableYears(allConsumptions, allStops, allCosts);
    Integer currentOdometer = computeCurrentOdometer(allConsumptions, allCosts);

    List<ConsumptionEntity> consumptions =
        allConsumptions.stream().filter(c -> matchesPeriod(c.getDate(), period, now)).toList();
    List<StopEntity> stops =
        allStops.stream().filter(s -> matchesPeriod(s.getDate(), period, now)).toList();
    List<CostEntity> costs =
        allCosts.stream().filter(c -> matchesPeriod(c.getDate(), period, now)).toList();

    List<ActiveTyreGroup> activeTyres = groupActiveTyres(mountedTyres);

    boolean hasData =
        !consumptions.isEmpty() || !stops.isEmpty() || !costs.isEmpty() || !activeTyres.isEmpty();

    List<ConsumptionEntity> measured =
        consumptions.stream()
            .filter(
                c ->
                    !c.isFirstFuel()
                        && c.getConsumption() != null
                        && c.getTripKilometres() != null
                        && c.getTripKilometres() > 0)
            .toList();

    int trackedKilometres =
        measured.stream().mapToInt(ConsumptionEntity::getTripKilometres).sum();

    OffsetDateTime[] bounds = computeDateBounds(consumptions, stops, costs);
    String firstRecordDate = bounds[0] != null ? bounds[0].toString() : null;
    String lastRecordDate = bounds[1] != null ? bounds[1].toString() : null;

    double activeMonths = computeActiveMonths(period, bounds[0], bounds[1], now);

    FuelStats fuelStats = computeFuelStats(measured, consumptions.size(), stops.size());
    CostStats costStats =
        computeCostStats(stops, consumptions, costs, trackedKilometres, activeMonths);
    FuelPriceStats fuelPriceStats = computeFuelPriceStats(stops);
    DrivingImpactStats drivingImpactStats = computeDrivingImpactStats(measured);
    ActivityStats activityStats =
        computeActivityStats(
            allConsumptions, allStops, consumptions, trackedKilometres, activeMonths, now);

    return new VehicleStatisticsDto(
        period,
        availableYears,
        hasData,
        firstRecordDate,
        lastRecordDate,
        currentOdometer,
        trackedKilometres > 0 ? trackedKilometres : null,
        fuelStats,
        costStats,
        fuelPriceStats,
        drivingImpactStats,
        activityStats,
        activeTyres);
  }

  private String normalizePeriod(String rawPeriod) {
    if (rawPeriod == null || rawPeriod.isBlank()) {
      return "all";
    }
    String normalized = rawPeriod.trim().toLowerCase(Locale.ROOT);
    if ("all".equals(normalized) || "12m".equals(normalized)) {
      return normalized;
    }
    if (YEAR_PATTERN.matcher(normalized).matches()) {
      return normalized;
    }
    throw new ResponseStatusException(
        HttpStatus.BAD_REQUEST, "Invalid period. Expected 'all', '12m', or a 4-digit year.");
  }

  private boolean matchesPeriod(OffsetDateTime date, String period, OffsetDateTime now) {
    if (date == null) {
      return false;
    }
    if ("all".equals(period)) {
      return true;
    }
    if ("12m".equals(period)) {
      return !date.isBefore(now.minusMonths(12));
    }
    int year = Integer.parseInt(period);
    return date.getYear() == year;
  }

  private List<Integer> computeAvailableYears(
      List<ConsumptionEntity> consumptions, List<StopEntity> stops, List<CostEntity> costs) {
    TreeSet<Integer> years = new TreeSet<>(Comparator.reverseOrder());
    consumptions.stream()
        .map(ConsumptionEntity::getDate)
        .filter(Objects::nonNull)
        .forEach(d -> years.add(d.getYear()));
    stops.stream()
        .map(StopEntity::getDate)
        .filter(Objects::nonNull)
        .forEach(d -> years.add(d.getYear()));
    costs.stream()
        .map(CostEntity::getDate)
        .filter(Objects::nonNull)
        .forEach(d -> years.add(d.getYear()));
    return new ArrayList<>(years);
  }

  private Integer computeCurrentOdometer(
      List<ConsumptionEntity> consumptions, List<CostEntity> costs) {
    Integer maxConsumptionOdo =
        consumptions.stream()
            .map(ConsumptionEntity::getEndKilometres)
            .filter(Objects::nonNull)
            .max(Integer::compareTo)
            .orElse(null);
    Integer maxCostOdo =
        costs.stream()
            .map(CostEntity::getOdo)
            .filter(Objects::nonNull)
            .max(Integer::compareTo)
            .orElse(null);
    if (maxConsumptionOdo == null) {
      return maxCostOdo;
    }
    if (maxCostOdo == null) {
      return maxConsumptionOdo;
    }
    return Math.max(maxConsumptionOdo, maxCostOdo);
  }

  private OffsetDateTime[] computeDateBounds(
      List<ConsumptionEntity> consumptions, List<StopEntity> stops, List<CostEntity> costs) {
    OffsetDateTime min = null;
    OffsetDateTime max = null;
    List<OffsetDateTime> dates = new ArrayList<>();
    consumptions.stream()
        .map(ConsumptionEntity::getDate)
        .filter(Objects::nonNull)
        .forEach(dates::add);
    stops.stream().map(StopEntity::getDate).filter(Objects::nonNull).forEach(dates::add);
    costs.stream().map(CostEntity::getDate).filter(Objects::nonNull).forEach(dates::add);

    for (OffsetDateTime date : dates) {
      if (min == null || date.isBefore(min)) {
        min = date;
      }
      if (max == null || date.isAfter(max)) {
        max = date;
      }
    }
    return new OffsetDateTime[] {min, max};
  }

  private double computeActiveMonths(
      String period, OffsetDateTime firstDate, OffsetDateTime lastDate, OffsetDateTime now) {
    if (firstDate == null) {
      return 1.0;
    }
    if ("12m".equals(period)) {
      double daysSinceFirst = Math.max(0.0, Duration.between(firstDate, now).toHours() / 24.0);
      return Math.min(12.0, Math.max(1.0, daysSinceFirst / DAYS_PER_MONTH));
    }
    OffsetDateTime end = lastDate != null ? lastDate : now;
    if (YEAR_PATTERN.matcher(period).matches()) {
      int year = Integer.parseInt(period);
      if (year == now.getYear() && now.isAfter(end)) {
        end = now;
      }
    }
    double days = Math.max(0.0, Duration.between(firstDate, end).toHours() / 24.0);
    return Math.max(1.0, days / DAYS_PER_MONTH);
  }

  private double effectiveLitres(ConsumptionEntity consumption) {
    if (consumption.getSumLitres() > 0) {
      return consumption.getSumLitres();
    }
    if (consumption.getStopEntities() != null && !consumption.getStopEntities().isEmpty()) {
      return consumption.getStopEntities().stream().mapToDouble(StopEntity::getLitres).sum();
    }
    return 0.0;
  }

  private Double weightedAverageConsumption(List<ConsumptionEntity> list) {
    if (list == null || list.isEmpty()) {
      return null;
    }
    double sumLitres = 0.0;
    double sumTrips = 0.0;
    for (ConsumptionEntity c : list) {
      if (c.getTripKilometres() != null && c.getTripKilometres() > 0) {
        sumLitres += effectiveLitres(c);
        sumTrips += c.getTripKilometres();
      }
    }
    if (sumTrips <= 0) {
      return null;
    }
    return sumLitres * 100.0 / sumTrips;
  }

  private FuelStats computeFuelStats(
      List<ConsumptionEntity> measured, int fullRefuelCount, int totalStopCount) {
    if (measured.isEmpty() && fullRefuelCount == 0 && totalStopCount == 0) {
      return null;
    }
    if (measured.isEmpty()) {
      return new FuelStats(
          null,
          null,
          null,
          null,
          null,
          null,
          null,
          null,
          null,
          null,
          null,
          fullRefuelCount,
          totalStopCount);
    }

    Double weightedAvg = weightedAverageConsumption(measured);

    List<ConsumptionEntity> sortedByConsumption =
        measured.stream().sorted(Comparator.comparingDouble(ConsumptionEntity::getConsumption)).toList();

    double median;
    int size = sortedByConsumption.size();
    if (size % 2 == 0) {
      median =
          (sortedByConsumption.get(size / 2 - 1).getConsumption()
                  + sortedByConsumption.get(size / 2).getConsumption())
              / 2.0;
    } else {
      median = sortedByConsumption.get(size / 2).getConsumption();
    }

    ConsumptionEntity minEntity = sortedByConsumption.get(0);
    ConsumptionEntity maxEntity = sortedByConsumption.get(size - 1);

    Double recentAvg = null;
    Double recentDelta = null;
    if (size >= RECENT_REFUEL_WINDOW) {
      recentAvg = weightedAverageConsumption(measured.subList(0, RECENT_REFUEL_WINDOW));
      if (recentAvg != null && weightedAvg != null) {
        recentDelta = recentAvg - weightedAvg;
      }
    }

    ConsumptionEntity longest =
        measured.stream()
            .max(Comparator.comparingInt(ConsumptionEntity::getTripKilometres))
            .orElse(null);

    double avgKmPerTank =
        measured.stream().mapToInt(ConsumptionEntity::getTripKilometres).average().orElse(0.0);

    return new FuelStats(
        weightedAvg,
        median,
        minEntity.getConsumption(),
        minEntity.getId(),
        maxEntity.getConsumption(),
        maxEntity.getId(),
        recentAvg,
        recentDelta,
        longest != null ? longest.getTripKilometres() : null,
        longest != null ? longest.getId() : null,
        avgKmPerTank > 0 ? avgKmPerTank : null,
        fullRefuelCount,
        totalStopCount);
  }

  private double resolveStopTotalPrice(StopEntity stop) {
    if (stop.getTotalPrice() != null) {
      return stop.getTotalPrice();
    }
    if (stop.getLitres() > 0 && stop.getPricePerLitre() != null) {
      return stop.getLitres() * stop.getPricePerLitre();
    }
    return 0.0;
  }

  private CostStats computeCostStats(
      List<StopEntity> stops,
      List<ConsumptionEntity> consumptions,
      List<CostEntity> costs,
      int trackedKilometres,
      double activeMonths) {
    double fuelCost;
    if (!stops.isEmpty()) {
      fuelCost = stops.stream().mapToDouble(this::resolveStopTotalPrice).sum();
    } else {
      fuelCost =
          consumptions.stream()
              .map(ConsumptionEntity::getSumTotalPrice)
              .filter(Objects::nonNull)
              .mapToDouble(Double::doubleValue)
              .sum();
    }

    double otherCostsNet = 0.0;
    Map<String, CategoryAccumulator> categoryMap = new LinkedHashMap<>();

    for (CostEntity cost : costs) {
      double price = cost.getSumPrice() != null ? cost.getSumPrice() : 0.0;
      double refund = cost.getRefundAmount() != null ? cost.getRefundAmount() : 0.0;
      double net = price - refund;
      otherCostsNet += net;

      String categoryName =
          cost.getCostType() != null
                  && cost.getCostType().getName() != null
                  && !cost.getCostType().getName().isBlank()
              ? cost.getCostType().getName().trim()
              : "Ostalo";
      CategoryAccumulator acc =
          categoryMap.computeIfAbsent(categoryName, ignored -> new CategoryAccumulator());
      acc.amount += net;
      acc.count += 1;
    }

    if (fuelCost > 0) {
      CategoryAccumulator fuelAcc =
          categoryMap.computeIfAbsent("Gorivo", ignored -> new CategoryAccumulator());
      fuelAcc.amount += fuelCost;
      fuelAcc.count += stops.isEmpty() ? consumptions.size() : stops.size();
    }

    double totalCost = fuelCost + otherCostsNet;
    if (totalCost == 0.0 && stops.isEmpty() && costs.isEmpty()) {
      return null;
    }

    Double costPerKm = trackedKilometres > 0 ? totalCost / trackedKilometres : null;
    Double costPer100Km = costPerKm != null ? costPerKm * 100.0 : null;
    Double fuelCostPer100Km =
        trackedKilometres > 0 ? fuelCost * 100.0 / trackedKilometres : null;
    double avgMonthlyCost = totalCost / activeMonths;
    double avgYearlyCost = avgMonthlyCost * 12.0;

    List<CostCategoryStat> categories =
        categoryMap.entrySet().stream()
            .filter(entry -> entry.getValue().amount != 0.0)
            .sorted(Comparator.comparingDouble((Map.Entry<String, CategoryAccumulator> e) -> e.getValue().amount).reversed())
            .map(
                entry -> {
                  double amount = entry.getValue().amount;
                  double pct = totalCost > 0 ? (amount * 100.0 / totalCost) : 0.0;
                  return new CostCategoryStat(
                      entry.getKey(), amount, pct, entry.getValue().count);
                })
            .toList();

    return new CostStats(
        fuelCost,
        otherCostsNet,
        totalCost,
        costPerKm,
        costPer100Km,
        fuelCostPer100Km,
        avgMonthlyCost,
        avgYearlyCost,
        categories);
  }

  private FuelPriceStats computeFuelPriceStats(List<StopEntity> stops) {
    if (stops.isEmpty()) {
      return null;
    }

    double totalLitres = stops.stream().mapToDouble(StopEntity::getLitres).sum();

    List<StopEntity> pricedStops =
        stops.stream()
            .filter(s -> s.getPricePerLitre() != null && s.getPricePerLitre() > 0)
            .toList();

    Double avgPrice = null;
    Double minPrice = null;
    Long minPriceConsumptionId = null;
    Double maxPrice = null;
    Long maxPriceConsumptionId = null;

    if (!pricedStops.isEmpty()) {
      double pricedLitres = pricedStops.stream().mapToDouble(StopEntity::getLitres).sum();
      if (pricedLitres > 0) {
        double weightedSum =
            pricedStops.stream().mapToDouble(s -> s.getPricePerLitre() * s.getLitres()).sum();
        avgPrice = weightedSum / pricedLitres;
      } else {
        avgPrice =
            pricedStops.stream().mapToDouble(StopEntity::getPricePerLitre).average().orElse(0.0);
      }

      StopEntity cheapest =
          pricedStops.stream()
              .min(Comparator.comparingDouble(StopEntity::getPricePerLitre))
              .orElse(null);
      if (cheapest != null) {
        minPrice = cheapest.getPricePerLitre();
        minPriceConsumptionId =
            cheapest.getPartOfConsumption() != null ? cheapest.getPartOfConsumption().getId() : null;
      }

      StopEntity priciest =
          pricedStops.stream()
              .max(Comparator.comparingDouble(StopEntity::getPricePerLitre))
              .orElse(null);
      if (priciest != null) {
        maxPrice = priciest.getPricePerLitre();
        maxPriceConsumptionId =
            priciest.getPartOfConsumption() != null ? priciest.getPartOfConsumption().getId() : null;
      }
    }

    Map<Long, StationAccumulator> stationMap = new HashMap<>();
    for (StopEntity stop : stops) {
      if (stop.getPetrolStation() == null || stop.getPetrolStation().getId() == null) {
        continue;
      }
      Long stationId = stop.getPetrolStation().getId();
      String brand =
          stop.getPetrolStation().getBrand() != null ? stop.getPetrolStation().getBrand() : "?";
      StationAccumulator acc =
          stationMap.computeIfAbsent(stationId, ignored -> new StationAccumulator(stationId, brand));
      acc.stopCount++;
      acc.totalLitres += stop.getLitres();
      if (stop.getPricePerLitre() != null && stop.getPricePerLitre() > 0) {
        if (stop.getLitres() > 0) {
          acc.weightedPriceSum += stop.getPricePerLitre() * stop.getLitres();
          acc.pricedLitres += stop.getLitres();
        } else {
          acc.fallbackPriceSum += stop.getPricePerLitre();
          acc.fallbackPriceCount++;
        }
      }
    }

    final int totalStops = stops.size();
    List<StationStat> topStations =
        stationMap.values().stream()
            .sorted(
                Comparator.comparingInt((StationAccumulator a) -> a.stopCount)
                    .reversed()
                    .thenComparing(
                        Comparator.comparingDouble((StationAccumulator a) -> a.totalLitres)
                            .reversed()))
            .limit(TOP_STATIONS_LIMIT)
            .map(
                acc -> {
                  double share =
                      totalStops > 0 ? acc.stopCount * 100.0 / totalStops : 0.0;
                  Double stationAvgPrice = null;
                  if (acc.pricedLitres > 0) {
                    stationAvgPrice = acc.weightedPriceSum / acc.pricedLitres;
                  } else if (acc.fallbackPriceCount > 0) {
                    stationAvgPrice = acc.fallbackPriceSum / acc.fallbackPriceCount;
                  }
                  return new StationStat(
                      acc.id,
                      acc.brand,
                      acc.stopCount,
                      share,
                      acc.totalLitres,
                      stationAvgPrice);
                })
            .toList();

    Map<String, CountryAccumulator> countryMap = new HashMap<>();
    for (StopEntity stop : stops) {
      if (stop.getCountryCode() == null || stop.getCountryCode().isBlank()) {
        continue;
      }
      String code = stop.getCountryCode().trim().toUpperCase(Locale.ROOT);
      CountryAccumulator acc =
          countryMap.computeIfAbsent(code, ignored -> new CountryAccumulator(code));
      acc.stopCount++;
      acc.totalLitres += stop.getLitres();
    }

    List<CountryStat> countries =
        countryMap.values().stream()
            .sorted(
                Comparator.comparingInt((CountryAccumulator a) -> a.stopCount)
                    .reversed()
                    .thenComparing(
                        Comparator.comparingDouble((CountryAccumulator a) -> a.totalLitres)
                            .reversed()))
            .map(acc -> new CountryStat(acc.countryCode, acc.stopCount, acc.totalLitres))
            .toList();

    return new FuelPriceStats(
        totalLitres,
        avgPrice,
        minPrice,
        minPriceConsumptionId,
        maxPrice,
        maxPriceConsumptionId,
        topStations,
        countries);
  }

  private DrivingImpactStats computeDrivingImpactStats(List<ConsumptionEntity> measured) {
    if (measured.isEmpty()) {
      return null;
    }

    int cityKm = 0;
    int ruralKm = 0;
    int motorwayKm = 0;
    for (ConsumptionEntity c : measured) {
      if (c.getCityDriving() != null && c.getCityDriving() > 0) {
        cityKm += c.getCityDriving();
      }
      if (c.getRuralDriving() != null && c.getRuralDriving() > 0) {
        ruralKm += c.getRuralDriving();
      }
      if (c.getMotorwayDriving() != null && c.getMotorwayDriving() > 0) {
        motorwayKm += c.getMotorwayDriving();
      }
    }

    int totalRoadKm = cityKm + ruralKm + motorwayKm;
    Double cityPct = totalRoadKm > 0 ? cityKm * 100.0 / totalRoadKm : null;
    Double ruralPct = totalRoadKm > 0 ? ruralKm * 100.0 / totalRoadKm : null;
    Double motorwayPct = totalRoadKm > 0 ? motorwayKm * 100.0 / totalRoadKm : null;

    FlagStats eco = computeFlagStats(measured, c -> Boolean.TRUE.equals(c.getEcoDriving()));
    FlagStats normal = computeFlagStats(measured, c -> Boolean.TRUE.equals(c.getNormalDriving()));
    FlagStats spirited =
        computeFlagStats(measured, c -> Boolean.TRUE.equals(c.getSpiritedDriving()));

    FlagStats roofBox = computeFlagStats(measured, c -> Boolean.TRUE.equals(c.getRoofBox()));
    Double withoutRoofBoxAvg =
        roofBox.count > 0
            ? weightedAverageConsumption(
                measured.stream().filter(c -> !Boolean.TRUE.equals(c.getRoofBox())).toList())
            : null;

    FlagStats queues = computeFlagStats(measured, c -> Boolean.TRUE.equals(c.getStuckInQueues()));
    Double withoutQueuesAvg =
        queues.count > 0
            ? weightedAverageConsumption(
                measured.stream().filter(c -> !Boolean.TRUE.equals(c.getStuckInQueues())).toList())
            : null;

    FlagStats winter =
        computeFlagStats(
            measured,
            c -> c.getDate() != null && WINTER_MONTHS.contains(c.getDate().getMonthValue()));
    FlagStats summer =
        computeFlagStats(
            measured,
            c -> c.getDate() != null && !WINTER_MONTHS.contains(c.getDate().getMonthValue()));

    boolean hasAny =
        totalRoadKm > 0
            || eco.count > 0
            || normal.count > 0
            || spirited.count > 0
            || roofBox.count > 0
            || queues.count > 0
            || winter.count > 0
            || summer.count > 0;
    if (!hasAny) {
      return null;
    }

    return new DrivingImpactStats(
        totalRoadKm > 0 ? cityKm : null,
        totalRoadKm > 0 ? ruralKm : null,
        totalRoadKm > 0 ? motorwayKm : null,
        cityPct,
        ruralPct,
        motorwayPct,
        eco.avg,
        eco.count > 0 ? eco.count : null,
        normal.avg,
        normal.count > 0 ? normal.count : null,
        spirited.avg,
        spirited.count > 0 ? spirited.count : null,
        roofBox.avg,
        withoutRoofBoxAvg,
        roofBox.count > 0 ? roofBox.count : null,
        queues.avg,
        withoutQueuesAvg,
        queues.count > 0 ? queues.count : null,
        winter.avg,
        winter.count > 0 ? winter.count : null,
        summer.avg,
        summer.count > 0 ? summer.count : null);
  }

  private FlagStats computeFlagStats(
      List<ConsumptionEntity> measured, Predicate<ConsumptionEntity> predicate) {
    List<ConsumptionEntity> matching = measured.stream().filter(predicate).toList();
    return new FlagStats(weightedAverageConsumption(matching), matching.size());
  }

  private ActivityStats computeActivityStats(
      List<ConsumptionEntity> allConsumptions,
      List<StopEntity> allStops,
      List<ConsumptionEntity> periodConsumptions,
      int trackedKilometres,
      double activeMonths,
      OffsetDateTime now) {
    Double avgKmPerMonth = trackedKilometres > 0 ? trackedKilometres / activeMonths : null;
    Double projectedKmPerYear = avgKmPerMonth != null ? avgKmPerMonth * 12.0 : null;

    Double avgDaysBetweenRefuels = null;
    List<OffsetDateTime> consumptionDates =
        periodConsumptions.stream()
            .map(ConsumptionEntity::getDate)
            .filter(Objects::nonNull)
            .sorted()
            .toList();
    if (consumptionDates.size() >= 2) {
      double totalDays =
          Duration.between(
                      consumptionDates.get(0), consumptionDates.get(consumptionDates.size() - 1))
                  .toHours()
              / 24.0;
      avgDaysBetweenRefuels = totalDays / (consumptionDates.size() - 1.0);
    }

    OffsetDateTime latestRefuel = null;
    for (ConsumptionEntity c : allConsumptions) {
      if (c.getDate() != null && (latestRefuel == null || c.getDate().isAfter(latestRefuel))) {
        latestRefuel = c.getDate();
      }
    }
    for (StopEntity s : allStops) {
      if (s.getDate() != null && (latestRefuel == null || s.getDate().isAfter(latestRefuel))) {
        latestRefuel = s.getDate();
      }
    }
    Integer daysSinceLastRefuel =
        latestRefuel != null
            ? (int) Math.max(0L, Duration.between(latestRefuel, now).toDays())
            : null;

    if (avgKmPerMonth == null
        && avgDaysBetweenRefuels == null
        && daysSinceLastRefuel == null) {
      return null;
    }

    return new ActivityStats(
        avgKmPerMonth, projectedKmPerYear, avgDaysBetweenRefuels, daysSinceLastRefuel);
  }

  private List<ActiveTyreGroup> groupActiveTyres(List<TyreEntity> mountedTyres) {
    if (mountedTyres == null || mountedTyres.isEmpty()) {
      return List.of();
    }
    Map<String, TyreAccumulator> grouped = new LinkedHashMap<>();
    for (TyreEntity tyre : mountedTyres) {
      String make = tyre.getMake() != null ? tyre.getMake().trim() : "";
      String model = tyre.getModel() != null ? tyre.getModel().trim() : "";
      String size = tyre.getSize() != null ? tyre.getSize().trim() : "";
      String type = tyre.getType() != null ? tyre.getType().trim() : "";
      String key =
          make.toLowerCase(Locale.ROOT)
              + "|"
              + model.toLowerCase(Locale.ROOT)
              + "|"
              + size.toLowerCase(Locale.ROOT)
              + "|"
              + type.toLowerCase(Locale.ROOT);
      TyreAccumulator acc =
          grouped.computeIfAbsent(key, ignored -> new TyreAccumulator(make, model, size, type));
      acc.count++;
      acc.maxDistance = Math.max(acc.maxDistance, tyre.getDistanceDriven());
    }
    return grouped.values().stream()
        .map(
            acc ->
                new ActiveTyreGroup(
                    acc.make, acc.model, acc.size, acc.type, acc.count, acc.maxDistance))
        .toList();
  }

  private static final class CategoryAccumulator {
    double amount;
    int count;
  }

  private static final class StationAccumulator {
    final Long id;
    final String brand;
    int stopCount;
    double totalLitres;
    double weightedPriceSum;
    double pricedLitres;
    double fallbackPriceSum;
    int fallbackPriceCount;

    StationAccumulator(Long id, String brand) {
      this.id = id;
      this.brand = brand;
    }
  }

  private static final class CountryAccumulator {
    final String countryCode;
    int stopCount;
    double totalLitres;

    CountryAccumulator(String countryCode) {
      this.countryCode = countryCode;
    }
  }

  private record FlagStats(Double avg, int count) {}

  private static final class TyreAccumulator {
    final String make;
    final String model;
    final String size;
    final String type;
    int count;
    int maxDistance;

    TyreAccumulator(String make, String model, String size, String type) {
      this.make = make;
      this.model = model;
      this.size = size;
      this.type = type;
    }
  }
}
