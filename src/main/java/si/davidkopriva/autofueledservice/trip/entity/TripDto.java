package si.davidkopriva.autofueledservice.trip.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

@JsonInclude(Include.NON_NULL)
public record TripDto(
    Long id,
    String name,
    String start,
    String finish,
    boolean comingBack,
    Integer cityDriving,
    Integer ruralDriving,
    Integer motorwayDriving,
    boolean temporary) {

  public TripDto(TripEntity entity) {
    this(
        entity.getId(),
        entity.getName(),
        entity.getStart(),
        entity.getFinish(),
        entity.isComingBack(),
        entity.getCityDriving(),
        entity.getRuralDriving(),
        entity.getMotorwayDriving(),
        entity.isTemporary());
  }
}
