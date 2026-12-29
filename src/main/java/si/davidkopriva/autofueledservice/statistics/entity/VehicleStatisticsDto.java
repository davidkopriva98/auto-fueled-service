package si.davidkopriva.autofueledservice.statistics.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import java.util.List;

@JsonInclude(Include.NON_NULL)
public record VehicleStatisticsDto(
    String period,
    List<Integer> availableYears,
    boolean hasData,
    String firstRecordDate,
    String lastRecordDate,
    Integer currentOdometer,
    Integer trackedKilometres,
    FuelStats fuel,
    CostStats costs,
    FuelPriceStats fuelPrices,
    DrivingImpactStats drivingImpact,
    ActivityStats activity,
    List<ActiveTyreGroup> activeTyres) {

  @JsonInclude(Include.NON_NULL)
  public record FuelStats(
      Double weightedAverage,
      Double median,
      Double min,
      Long minId,
      Double max,
      Long maxId,
      Double recentAverage,
      Double recentDelta,
      Integer longestRangeKm,
      Long longestRangeId,
      Double avgKmPerTank,
      Integer fullRefuelCount,
      Integer totalStopCount) {}

  @JsonInclude(Include.NON_NULL)
  public record CostStats(
      Double fuelCost,
      Double otherCostsNet,
      Double totalCost,
      Double costPerKm,
      Double costPer100Km,
      Double fuelCostPer100Km,
      Double avgMonthlyCost,
      Double avgYearlyCost,
      List<CostCategoryStat> categories) {}

  @JsonInclude(Include.NON_NULL)
  public record CostCategoryStat(String name, Double amount, Double percentage, Integer count) {}

  @JsonInclude(Include.NON_NULL)
  public record FuelPriceStats(
      Double totalLitres,
      Double avgPricePerLitre,
      Double minPricePerLitre,
      Long minPriceConsumptionId,
      Double maxPricePerLitre,
      Long maxPriceConsumptionId,
      List<StationStat> topStations,
      List<CountryStat> countries) {}

  @JsonInclude(Include.NON_NULL)
  public record StationStat(
      Long id,
      String brand,
      Integer stopCount,
      Double sharePercent,
      Double totalLitres,
      Double avgPricePerLitre) {}

  @JsonInclude(Include.NON_NULL)
  public record CountryStat(String countryCode, Integer stopCount, Double totalLitres) {}

  @JsonInclude(Include.NON_NULL)
  public record DrivingImpactStats(
      Integer cityKm,
      Integer ruralKm,
      Integer motorwayKm,
      Double cityPercent,
      Double ruralPercent,
      Double motorwayPercent,
      Double ecoAvg,
      Integer ecoCount,
      Double normalAvg,
      Integer normalCount,
      Double spiritedAvg,
      Integer spiritedCount,
      Double roofBoxAvg,
      Double withoutRoofBoxAvg,
      Integer roofBoxCount,
      Double queuesAvg,
      Double withoutQueuesAvg,
      Integer queuesCount,
      Double winterAvg,
      Integer winterCount,
      Double summerAvg,
      Integer summerCount) {}

  @JsonInclude(Include.NON_NULL)
  public record ActivityStats(
      Double avgKmPerMonth,
      Double projectedKmPerYear,
      Double avgDaysBetweenRefuels,
      Integer daysSinceLastRefuel) {}

  @JsonInclude(Include.NON_NULL)
  public record ActiveTyreGroup(
      String make,
      String model,
      String size,
      String type,
      Integer tyreCount,
      Integer distanceDriven) {}
}
