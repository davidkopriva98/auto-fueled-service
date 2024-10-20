package si.davidkopriva.autofueledservice.savedroute.entity;

public record SavedRouteDto(
    Long id, String name, Integer cityDriving, Integer ruralDriving, Integer motorwayDriving) {

  public SavedRouteDto(SavedRouteEntity entity) {
    this(
        entity.getId(),
        entity.getName(),
        entity.getCityDriving(),
        entity.getRuralDriving(),
        entity.getMotorwayDriving());
  }
}
