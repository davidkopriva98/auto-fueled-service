package si.davidkopriva.autofueledservice.map.entity;

import java.util.List;

public record GHRouteBySpeed(Double speedLimit, double distance, List<Integer> pointsIndex) {}
