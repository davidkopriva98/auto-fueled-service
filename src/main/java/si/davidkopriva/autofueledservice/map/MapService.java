package si.davidkopriva.autofueledservice.map;

import com.graphhopper.GHRequest;
import com.graphhopper.GHResponse;
import com.graphhopper.api.GraphHopperGeocoding;
import com.graphhopper.api.GraphHopperWeb;
import com.graphhopper.api.model.GHGeocodingEntry;
import com.graphhopper.api.model.GHGeocodingRequest;
import com.graphhopper.api.model.GHGeocodingResponse;
import com.graphhopper.util.Parameters;
import com.graphhopper.util.details.PathDetail;
import com.graphhopper.util.shapes.GHPoint;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import si.davidkopriva.autofueledservice.map.entity.GHRoute;
import si.davidkopriva.autofueledservice.map.entity.GHRouteBySpeed;
import si.davidkopriva.autofueledservice.map.entity.GhPoint;

@Service
public class MapService {

  @Value("${graphhopper.key}")
  private String apiKey;

  public List<GHGeocodingEntry> getGeocoding(String address) {

    GraphHopperGeocoding gh = prepareGH();

    GHGeocodingRequest request =
        new GHGeocodingRequest(false, null, address, "sl", 5, "nominatim", -1);

    GHGeocodingResponse response = gh.geocode(request);

    return response.getHits();
  }

  public List<GHGeocodingEntry> getReverseGeocoding(double lat, double lon) {

    GraphHopperGeocoding gh = prepareGH();

    GHGeocodingRequest request =
        new GHGeocodingRequest(true, new GHPoint(lat, lon), null, "sl", 5, "nominatim", -1);

    GHGeocodingResponse response = gh.geocode(request);

    return response.getHits();
  }

  public List<GHRoute> postRouting(
      double fromLat,
      double fromLon,
      double toLat,
      double toLon,
      Double waypointLat,
      Double waypointLon) {
    GraphHopperWeb gh = new GraphHopperWeb();
    gh.setKey(this.apiKey);
    gh.setDownloader(
        new OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .build());

    GHRequest request = new GHRequest().addPoint(new GHPoint(fromLat, fromLon));

    if (waypointLat != null && waypointLon != null) {
      request.addPoint(new GHPoint(waypointLat, waypointLon));
    } else {
      request.putHint("ch.disable", true).setAlgorithm(Parameters.Algorithms.ALT_ROUTE);
    }

    request
        .addPoint(new GHPoint(toLat, toLon))
        .putHint(Parameters.Routing.INSTRUCTIONS, false)
        .setSnapPreventions(List.of("ferry"))
        .setProfile("car")
        .setPathDetails(List.of("road_class", "distance", "max_speed"));

    GHResponse response = gh.route(request);
    List<GHRoute> routes = new ArrayList<>();

    response
        .getAll()
        .forEach(
            responsePath -> {
              List<GhPoint> points = new ArrayList<>();

              responsePath
                  .getPoints()
                  .forEach(
                      ghPoint3D -> points.add(new GhPoint(ghPoint3D.getLat(), ghPoint3D.getLon())));

              List<Integer> motorwayPointsIndex = new ArrayList<>();
              double motorwayDistance = 0;

              if (responsePath.getPathDetails().get("road_class").stream()
                  .anyMatch(roadClass -> roadClass.getValue().equals("motorway"))) {
                for (int i = 0; i < responsePath.getPathDetails().get("road_class").size(); i++) {
                  PathDetail roadClass = responsePath.getPathDetails().get("road_class").get(i);
                  if (roadClass.getValue().equals("motorway")) {
                    motorwayDistance +=
                        calculateDistance(
                            responsePath.getPathDetails().get("distance"),
                            roadClass.getFirst(),
                            roadClass.getLast());
                    for (int j = roadClass.getFirst(); j < roadClass.getLast(); j++) {
                      motorwayPointsIndex.add(j);
                    }
                  }
                }
              }

              List<GHRouteBySpeed> routeBySpeed = new ArrayList<>();
              responsePath
                  .getPathDetails()
                  .get("max_speed")
                  .forEach(
                      maxSpeed -> {
                        double distance =
                            calculateDistance(
                                responsePath.getPathDetails().get("distance"),
                                maxSpeed.getFirst(),
                                maxSpeed.getLast());
                        List<Integer> pointsIndex = new ArrayList<>();
                        for (int j = maxSpeed.getFirst(); j <= maxSpeed.getLast(); j++) {
                          pointsIndex.add(j);
                        }
                        routeBySpeed.add(
                            new GHRouteBySpeed(
                                (Double) maxSpeed.getValue(), distance, pointsIndex));
                      });

              GHRoute route =
                  new GHRoute(
                      responsePath == response.getBest(),
                      responsePath.getPathDetails().get("distance"),
                      responsePath.getPathDetails().get("road_class"),
                      responsePath.getPathDetails().get("max_speed"),
                      motorwayPointsIndex,
                      motorwayDistance,
                      responsePath.getDistance(),
                      routeBySpeed,
                      points);
              routes.add(route);
            });

    return routes;
  }

  private GraphHopperGeocoding prepareGH() {
    GraphHopperGeocoding gh = new GraphHopperGeocoding();
    gh.setKey(this.apiKey);

    gh.setDownloader(
        new OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .build());

    return gh;
  }

  private double calculateDistance(List<PathDetail> distances, int first, int last) {
    int startIndex =
        distances.indexOf(
            distances.stream().filter(distance -> distance.getFirst() == first).findFirst().get());
    int finishIndex =
        distances.indexOf(
                distances.stream().filter(distance -> distance.getLast() == last).findFirst().get())
            + 1;

    return distances.subList(startIndex, finishIndex).stream()
        .mapToDouble(value -> (double) value.getValue())
        .reduce(Double::sum)
        .getAsDouble();
  }
}
