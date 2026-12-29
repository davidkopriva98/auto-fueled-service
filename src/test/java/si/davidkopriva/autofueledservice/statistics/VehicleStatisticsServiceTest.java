package si.davidkopriva.autofueledservice.statistics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import si.davidkopriva.autofueledservice.consumption.ConsumptionRepository;
import si.davidkopriva.autofueledservice.consumption.entity.ConsumptionEntity;
import si.davidkopriva.autofueledservice.costs.cost.CostRepository;
import si.davidkopriva.autofueledservice.costs.entity.CostEntity;
import si.davidkopriva.autofueledservice.costs.entity.CostTypeEntity;
import si.davidkopriva.autofueledservice.petrolstation.entity.PetrolStationEntity;
import si.davidkopriva.autofueledservice.statistics.entity.VehicleStatisticsDto;
import si.davidkopriva.autofueledservice.stop.StopRepository;
import si.davidkopriva.autofueledservice.stop.entity.StopEntity;
import si.davidkopriva.autofueledservice.tyre.tyre.TyreRepository;
import si.davidkopriva.autofueledservice.tyre.tyre.entity.TyreEntity;

class VehicleStatisticsServiceTest {

  private static final long VEHICLE_ID = 7L;
  private static final OffsetDateTime NOW = OffsetDateTime.parse("2026-12-29T10:00:00+01:00");

  private ConsumptionRepository consumptionRepository;
  private StopRepository stopRepository;
  private CostRepository costRepository;
  private TyreRepository tyreRepository;
  private VehicleStatisticsService service;

  @BeforeEach
  void setUp() {
    consumptionRepository = mock(ConsumptionRepository.class);
    stopRepository = mock(StopRepository.class);
    costRepository = mock(CostRepository.class);
    tyreRepository = mock(TyreRepository.class);
    service =
        new VehicleStatisticsService(
            consumptionRepository, stopRepository, costRepository, tyreRepository);
  }

  private ConsumptionEntity consumption(
      long id,
      String date,
      int endKm,
      int tripKm,
      double litres,
      double consumptionVal,
      boolean firstFuel) {
    ConsumptionEntity c = new ConsumptionEntity();
    c.setId(id);
    c.setDate(OffsetDateTime.parse(date));
    c.setEndKilometres(endKm);
    c.setTripKilometres(tripKm);
    c.setSumLitres(litres);
    c.setConsumption(consumptionVal);
    c.setFirstFuel(firstFuel);
    return c;
  }

  private StopEntity stop(
      long id,
      String date,
      double litres,
      Double ppl,
      Double total,
      PetrolStationEntity station,
      String country,
      ConsumptionEntity parent) {
    StopEntity s = new StopEntity();
    s.setId(id);
    s.setDate(OffsetDateTime.parse(date));
    s.setLitres(litres);
    s.setPricePerLitre(ppl);
    s.setTotalPrice(total);
    s.setPetrolStation(station);
    s.setCountryCode(country);
    s.setPartOfConsumption(parent);
    return s;
  }

  private PetrolStationEntity station(long id, String brand) {
    PetrolStationEntity p = new PetrolStationEntity();
    p.setId(id);
    p.setBrand(brand);
    return p;
  }

  private CostEntity cost(long id, String date, String typeName, double sumPrice, Double refund, Integer odo) {
    CostEntity c = new CostEntity();
    c.setId(id);
    c.setDate(OffsetDateTime.parse(date));
    c.setSumPrice(sumPrice);
    c.setRefundAmount(refund);
    c.setOdo(odo);
    CostTypeEntity type = new CostTypeEntity();
    type.setName(typeName);
    c.setCostType(type);
    return c;
  }

  private TyreEntity tyre(long id, String make, String model, String size, String type, int dist) {
    TyreEntity t = new TyreEntity();
    t.setId(id);
    t.setMake(make);
    t.setModel(model);
    t.setSize(size);
    t.setType(type);
    t.setDistanceDriven(dist);
    t.setOnVehicle(true);
    t.setRetired(false);
    return t;
  }

  @Test
  void emptyVehicle_returnsHasDataFalseWithoutThrowing() {
    when(consumptionRepository.findByVehicleIdOrderByDateDesc(VEHICLE_ID)).thenReturn(List.of());
    when(stopRepository.findAllByVehicleId(VEHICLE_ID)).thenReturn(List.of());
    when(costRepository.findCostEntitiesByVehicleId(VEHICLE_ID)).thenReturn(List.of());
    when(tyreRepository
            .findByVehicleIdAndRetiredFalseAndOnVehicleTrueOrderByMakeAscModelAscPositionAsc(
                VEHICLE_ID))
        .thenReturn(List.of());

    VehicleStatisticsDto dto = service.getVehicleStatistics(VEHICLE_ID, "all", NOW);

    assertEquals("all", dto.period());
    assertFalse(dto.hasData());
    assertTrue(dto.availableYears().isEmpty());
    assertNull(dto.currentOdometer());
    assertNull(dto.fuel());
    assertNull(dto.costs());
    assertNull(dto.fuelPrices());
    assertNull(dto.drivingImpact());
    assertNull(dto.activity());
    assertTrue(dto.activeTyres().isEmpty());
  }

  @Test
  void invalidPeriod_throwsBadRequest() {
    ResponseStatusException ex =
        assertThrows(
            ResponseStatusException.class,
            () -> service.getVehicleStatistics(VEHICLE_ID, "last-week", NOW));
    assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
  }

  @Test
  void fullAggregation_computesFuelTcoPricesStationsDrivingImpactAndTyres() {
    ConsumptionEntity c6 = consumption(6L, "2026-12-20T10:00:00+01:00", 54500, 500, 35.0, 7.0, false);
    c6.setCityDriving(100);
    c6.setRuralDriving(200);
    c6.setMotorwayDriving(200);
    c6.setRoofBox(true);
    c6.setSpiritedDriving(true);

    ConsumptionEntity c5 = consumption(5L, "2026-11-15T10:00:00+01:00", 54000, 600, 36.0, 6.0, false);
    c5.setCityDriving(200);
    c5.setRuralDriving(200);
    c5.setMotorwayDriving(200);
    c5.setNormalDriving(true);
    c5.setStuckInQueues(true);

    ConsumptionEntity c4 = consumption(4L, "2026-07-10T10:00:00+01:00", 53400, 700, 35.0, 5.0, false);
    c4.setEcoDriving(true);

    ConsumptionEntity c3 = consumption(3L, "2026-06-01T10:00:00+01:00", 52700, 500, 30.0, 6.0, false);
    ConsumptionEntity c2 = consumption(2L, "2026-05-01T10:00:00+01:00", 52200, 500, 27.5, 5.5, false);
    ConsumptionEntity c1 = consumption(1L, "2025-12-01T10:00:00+01:00", 51700, 500, 32.0, 6.4, false);
    ConsumptionEntity c0 = consumption(0L, "2025-11-01T10:00:00+01:00", 51200, 0, 40.0, 8.0, true);

    PetrolStationEntity petrol = station(1L, "Petrol");
    PetrolStationEntity mol = station(2L, "MOL");

    List<StopEntity> stops =
        List.of(
            stop(10L, "2026-12-20T10:00:00+01:00", 35.0, 1.50, 52.50, petrol, "SI", c6),
            stop(9L, "2026-11-15T10:00:00+01:00", 36.0, 1.40, 50.40, petrol, "SI", c5),
            stop(8L, "2026-07-10T10:00:00+01:00", 35.0, 1.60, 56.00, mol, "AT", c4),
            stop(7L, "2026-06-01T10:00:00+01:00", 30.0, 1.50, 45.00, petrol, "si", c3),
            stop(6L, "2026-05-01T10:00:00+01:00", 27.5, 1.45, 39.88, mol, "HR", c2),
            stop(5L, "2025-12-01T10:00:00+01:00", 32.0, 1.35, 43.20, petrol, "SI", c1),
            stop(4L, "2025-11-01T10:00:00+01:00", 40.0, 1.50, 60.00, petrol, "SI", c0));

    List<CostEntity> costs =
        List.of(
            cost(1L, "2026-08-01T12:00:00+01:00", "Servis", 300.0, 50.0, 53500),
            cost(2L, "2025-12-10T12:00:00+01:00", "Zavarovanje", 500.0, null, 51800));

    List<TyreEntity> tyres =
        List.of(
            tyre(1L, "Continental", "WinterContact", "215/55 R17", "winter", 8400),
            tyre(2L, "Continental", "WinterContact", "215/55 R17", "winter", 8400),
            tyre(3L, "Continental", "WinterContact", "215/55 R17", "winter", 8400),
            tyre(4L, "Continental", "WinterContact", "215/55 R17", "winter", 8400));

    when(consumptionRepository.findByVehicleIdOrderByDateDesc(VEHICLE_ID))
        .thenReturn(List.of(c6, c5, c4, c3, c2, c1, c0));
    when(stopRepository.findAllByVehicleId(VEHICLE_ID)).thenReturn(stops);
    when(costRepository.findCostEntitiesByVehicleId(VEHICLE_ID)).thenReturn(costs);
    when(tyreRepository
            .findByVehicleIdAndRetiredFalseAndOnVehicleTrueOrderByMakeAscModelAscPositionAsc(
                VEHICLE_ID))
        .thenReturn(tyres);

    VehicleStatisticsDto dto = service.getVehicleStatistics(VEHICLE_ID, "all", NOW);

    assertTrue(dto.hasData());
    assertEquals(List.of(2026, 2025), dto.availableYears());
    assertEquals(54500, dto.currentOdometer());
    assertEquals(3300, dto.trackedKilometres());

    // Fuel stats exclude firstFuel (c0)
    assertNotNull(dto.fuel());
    assertEquals(195.5 * 100.0 / 3300.0, dto.fuel().weightedAverage(), 0.001);
    assertEquals(6.0, dto.fuel().median(), 0.001); // sorted: 5.0, 5.5, 6.0, 6.0, 6.4, 7.0
    assertEquals(5.0, dto.fuel().min(), 0.001);
    assertEquals(4L, dto.fuel().minId());
    assertEquals(7.0, dto.fuel().max(), 0.001);
    assertEquals(6L, dto.fuel().maxId());
    assertEquals(700, dto.fuel().longestRangeKm());
    assertEquals(4L, dto.fuel().longestRangeId());
    assertEquals(7, dto.fuel().fullRefuelCount());
    assertEquals(7, dto.fuel().totalStopCount());
    assertNotNull(dto.fuel().recentAverage());
    assertNotNull(dto.fuel().recentDelta());

    // TCO subtracts refundAmount (300 - 50 + 500 = 750)
    assertNotNull(dto.costs());
    assertEquals(346.98, dto.costs().fuelCost(), 0.01);
    assertEquals(750.0, dto.costs().otherCostsNet(), 0.01);
    assertEquals(1096.98, dto.costs().totalCost(), 0.01);
    assertEquals("Zavarovanje", dto.costs().categories().get(0).name());

    // Stations & countries
    assertNotNull(dto.fuelPrices());
    assertEquals(235.5, dto.fuelPrices().totalLitres(), 0.001);
    assertEquals(1.35, dto.fuelPrices().minPricePerLitre(), 0.001);
    assertEquals(1L, dto.fuelPrices().minPriceConsumptionId());
    assertEquals(1.60, dto.fuelPrices().maxPricePerLitre(), 0.001);
    assertEquals(4L, dto.fuelPrices().maxPriceConsumptionId());
    assertEquals("Petrol", dto.fuelPrices().topStations().get(0).brand());
    assertEquals(5, dto.fuelPrices().topStations().get(0).stopCount());
    assertEquals("SI", dto.fuelPrices().countries().get(0).countryCode());
    assertEquals(5, dto.fuelPrices().countries().get(0).stopCount());

    // Driving impact
    assertNotNull(dto.drivingImpact());
    assertEquals(300, dto.drivingImpact().cityKm());
    assertEquals(400, dto.drivingImpact().ruralKm());
    assertEquals(400, dto.drivingImpact().motorwayKm());
    assertEquals(7.0, dto.drivingImpact().roofBoxAvg(), 0.001);
    assertEquals(1, dto.drivingImpact().roofBoxCount());
    assertEquals(6.0, dto.drivingImpact().queuesAvg(), 0.001);
    assertEquals(3, dto.drivingImpact().winterCount());
    assertEquals(3, dto.drivingImpact().summerCount());

    // Active tyres grouped into 1 set of 4
    assertEquals(1, dto.activeTyres().size());
    assertEquals(4, dto.activeTyres().get(0).tyreCount());
    assertEquals(8400, dto.activeTyres().get(0).distanceDriven());
  }

  @Test
  void yearAndRolling12mFilters_scopeRecordsCorrectly() {
    ConsumptionEntity c2026 =
        consumption(2L, "2026-06-15T10:00:00+01:00", 52000, 600, 36.0, 6.0, false);
    ConsumptionEntity c2025 =
        consumption(1L, "2025-11-15T10:00:00+01:00", 51400, 500, 35.0, 7.0, false);
    when(consumptionRepository.findByVehicleIdOrderByDateDesc(VEHICLE_ID))
        .thenReturn(List.of(c2026, c2025));
    when(stopRepository.findAllByVehicleId(VEHICLE_ID)).thenReturn(List.of());
    when(costRepository.findCostEntitiesByVehicleId(VEHICLE_ID))
        .thenReturn(List.of(cost(1L, "2025-05-01T10:00:00+01:00", "Servis", 200.0, null, 50000)));
    when(tyreRepository
            .findByVehicleIdAndRetiredFalseAndOnVehicleTrueOrderByMakeAscModelAscPositionAsc(
                VEHICLE_ID))
        .thenReturn(List.of());

    VehicleStatisticsDto y2026 = service.getVehicleStatistics(VEHICLE_ID, "2026", NOW);
    assertEquals("2026", y2026.period());
    assertEquals(List.of(2026, 2025), y2026.availableYears());
    assertEquals(600, y2026.trackedKilometres());
    assertEquals(1, y2026.fuel().fullRefuelCount());
    assertNull(y2026.costs()); // 2025 cost filtered out

    VehicleStatisticsDto rolling = service.getVehicleStatistics(VEHICLE_ID, "12m", NOW);
    assertEquals("12m", rolling.period());
    assertEquals(600, rolling.trackedKilometres());
    assertEquals(52000, rolling.currentOdometer());
  }

  @Test
  void stopsWithoutPetrolStation_stillCountTowardsStationShareDenominator() {
    PetrolStationEntity petrol = station(1L, "Petrol");
    List<StopEntity> stops =
        List.of(
            stop(1L, "2026-12-01T10:00:00+01:00", 30.0, 1.50, 45.0, petrol, "SI", null),
            stop(2L, "2026-12-05T10:00:00+01:00", 30.0, 1.50, 45.0, petrol, "SI", null),
            stop(3L, "2026-12-10T10:00:00+01:00", 30.0, 1.50, 45.0, petrol, "SI", null),
            stop(4L, "2026-12-15T10:00:00+01:00", 30.0, 1.50, 45.0, null, "SI", null));

    when(consumptionRepository.findByVehicleIdOrderByDateDesc(VEHICLE_ID)).thenReturn(List.of());
    when(stopRepository.findAllByVehicleId(VEHICLE_ID)).thenReturn(stops);
    when(costRepository.findCostEntitiesByVehicleId(VEHICLE_ID)).thenReturn(List.of());
    when(tyreRepository
            .findByVehicleIdAndRetiredFalseAndOnVehicleTrueOrderByMakeAscModelAscPositionAsc(
                VEHICLE_ID))
        .thenReturn(List.of());

    VehicleStatisticsDto dto = service.getVehicleStatistics(VEHICLE_ID, "all", NOW);

    assertNotNull(dto.fuel());
    assertEquals(4, dto.fuel().totalStopCount());
    assertNotNull(dto.fuelPrices());
    assertEquals(1, dto.fuelPrices().topStations().size());
    assertEquals(3, dto.fuelPrices().topStations().get(0).stopCount());
    assertEquals(75.0, dto.fuelPrices().topStations().get(0).sharePercent(), 0.001);
  }
}
