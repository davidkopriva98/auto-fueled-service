package si.davidkopriva.autofueledservice.routes.entity;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.graphhopper.util.shapes.GHPoint;
import java.util.List;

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
    List<GHPoint> points,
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
        entity.getDecodedPoints(),
        entity.isTemporary());
  }
}
