package si.davidkopriva.autofueledservice.map.entity;

import com.graphhopper.util.details.PathDetail;
import java.util.List;

public record GHRoute(
    boolean best,
    List<PathDetail> distances,
    List<PathDetail> roadClass,
    List<PathDetail> maxSpeed,
    List<Integer> motorwayPointsIndex,
    double motorwayDistance,
    double distance,
    List<GHRouteBySpeed> routeBySpeeds,
    List<GhPoint> points) {}
