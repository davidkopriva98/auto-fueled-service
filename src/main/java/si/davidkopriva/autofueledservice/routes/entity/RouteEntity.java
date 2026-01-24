package si.davidkopriva.autofueledservice.routes.entity;


import com.graphhopper.util.shapes.GHPoint;
import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.helper.PolylineUtils;
import si.davidkopriva.autofueledservice.vehicles.entity.VehicleEntity;

@Entity
@Table(name = "routes")
@Getter
@Setter
@NoArgsConstructor
public class RouteEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, name = "start_location_name")
  private String startLocationName;

  @Column(nullable = false, name = "end_location_name")
  private String endLocationName;

  @Column
  private String description;

  @Column(
      columnDefinition = "TIMESTAMP WITH TIME ZONE",
      name = "created_at",
      insertable = false,
      updatable = false)
  private OffsetDateTime createdAt;

  @Column(
      columnDefinition = "TIMESTAMP WITH TIME ZONE",
      name = "modified_at",
      insertable = false,
      updatable = false)
  private OffsetDateTime modifiedAt;

  @Column(name = "created_by")
  private String createdBy;

  @Column(name = "modified_by")
  private String modifiedBy;

  @Column(name = "city_driving")
  private Integer cityDriving;

  @Column(name = "rural_driving")
  private Integer ruralDriving;

  @Column(name = "motorway_driving")
  private Integer motorwayDriving;

  @Column(name = "total_distance")
  private Integer totalDistance;

  @Column
  private boolean temporary;

  @Column(name = "points") private String points;

  @ManyToMany(mappedBy = "savedRoutes")
  private List<VehicleEntity> linkedVehicles;

  public RouteEntity(RouteDto routeDto) {
    if (routeDto.id() != null) {
      this.id = routeDto.id();
    }
    this.startLocationName = routeDto.startLocation();
    this.endLocationName = routeDto.endLocation();
    this.description = routeDto.description();
    this.cityDriving = routeDto.cityDriving();
    this.ruralDriving = routeDto.ruralDriving();
    this.motorwayDriving = routeDto.motorwayDriving();
    this.totalDistance = routeDto.totalDistance();
    this.points = encodePoints(routeDto.points());
    this.temporary = routeDto.temporary();
  }

  public List<GHPoint> getDecodedPoints() {
    if (points == null) {
      return Collections.emptyList();
    }

    return PolylineUtils.decodePolyline(points);
  }

  private String encodePoints(List<GHPoint> ghPoints) {
    return PolylineUtils.encodePolyline(ghPoints);
  }

}
