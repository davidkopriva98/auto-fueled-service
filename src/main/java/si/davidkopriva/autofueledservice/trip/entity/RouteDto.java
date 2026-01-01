package si.davidkopriva.autofueledservice.trip.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

@JsonInclude(Include.NON_NULL)
public record RouteDto(
    Long id,
    String startLocation,
    String endLocation,
    String description,
    Integer cityDriving,
    Integer ruralDriving,
    Integer motorwayDriving,
    Integer totalDistance,
    String graphhopperRouteData,
    boolean temporary) {

  public RouteDto(RouteEntity entity) {
    this(
        entity.getId(),
        entity.getStartLocationName(),
        entity.getEndLocationName(),
        entity.getDescription(),
        entity.getCityDriving(),
        entity.getRuralDriving(),
        entity.getMotorwayDriving(),
        entity.getTotalDistance(),
        entity.getGraphhopperRouteData(),
        entity.isTemporary());
  }
}
