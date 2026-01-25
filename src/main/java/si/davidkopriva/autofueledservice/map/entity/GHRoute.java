package si.davidkopriva.autofueledservice.map.entity;

import com.graphhopper.util.shapes.GHPoint;
import java.util.List;
import java.util.UUID;

public record GHRoute(
    UUID id,
    boolean best,
    GHRouteDistances distances,
    double distance,
    List<GHPoint> points) {}
