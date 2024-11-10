package si.davidkopriva.autofueledservice.trip.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

@JsonInclude(Include.NON_NULL)
public record TripDto(
    Long id,
    String name,
    String shortName,
    Integer cityDriving,
    Integer ruralDriving,
    Integer motorwayDriving,
    boolean temporary) {

  public TripDto(TripEntity entity) {
    this(
        entity.getId(),
        entity.getName(),
        entity.getShortName(),
        entity.getCityDriving(),
        entity.getRuralDriving(),
        entity.getMotorwayDriving(),
        entity.isTemporary());
  }
}
