package si.davidkopriva.autofueledservice.map.entity;

import org.jspecify.annotations.NonNull;

public record GHRouteDistances(double cityKm, double ruralKm, double motorwayKm) {
  @Override
  public @NonNull String toString() {
    return String.format("City: %.2f km, Rural: %.2f km, Motorway: %.2f km", cityKm, ruralKm, motorwayKm);
  }
}
