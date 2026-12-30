package si.davidkopriva.autofueledservice.map;

import com.google.gson.Gson;
import com.graphhopper.GHRequest;
import com.graphhopper.GHResponse;
import com.graphhopper.ResponsePath;
import com.graphhopper.api.GraphHopperGeocoding;
import com.graphhopper.api.GraphHopperWeb;
import com.graphhopper.api.model.GHGeocodingEntry;
import com.graphhopper.api.model.GHGeocodingRequest;
import com.graphhopper.api.model.GHGeocodingResponse;
import com.graphhopper.util.Parameters;
import com.graphhopper.util.Parameters.CH;
import com.graphhopper.util.PointList;
import com.graphhopper.util.details.PathDetail;
import com.graphhopper.util.shapes.GHPoint;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import si.davidkopriva.autofueledservice.map.entity.GHRoute;
import si.davidkopriva.autofueledservice.map.entity.GHRouteDistances;
import si.davidkopriva.autofueledservice.map.entity.NominatimGeocode;

@Service
public class MapService {

  private final OkHttpClient client = new OkHttpClient();
  private final String NOMINATIM_URL = "https://nominatim.openstreetmap.org/";

  @Value("${graphhopper.key}")
  private String apiKey;

  @Value("${spring.application.version}")
  private String version;

  @Value("${app.public-url:https://localhost}")
  private String publicUrl;

  private boolean isMotorway(String roadClass) {
    return roadClass.contains("motorway") || roadClass.contains("trunk");
  }

  private boolean isCity(String roadClass, double maxSpeed, String environment) {
    // Logic A: Explicit City Roads
    if (roadClass.equals("residential")
        || roadClass.equals("living_street")
        || roadClass.equals("service")) {
      return true;
    }

    // Logic B: The "Slow Primary" Rule
    // If it's a big road (Primary/Secondary) but speed is low (<= 50km/h),
    // it is likely inside a city.
    // Exceptions: On-ramps or construction might be slow but not "City"
    // But generally, 50km/h limit = City.
    return maxSpeed > 0 && maxSpeed <= 60;

    // Logic C: Environment checks (Optional)
    // Note: "tunnel" is common in both city and rural, so be careful using it to categorize.
    // But "ferry" is definitely not a city road drive.
  }

  private double calcDist(double fromLat, double fromLon, double toLat, double toLon) {
    double R = 6371000; // Radius of earth in meters
    double dLat = Math.toRadians(toLat - fromLat);
    double dLon = Math.toRadians(toLon - fromLon);
    double a =
        Math.sin(dLat / 2) * Math.sin(dLat / 2)
            + Math.cos(Math.toRadians(fromLat))
                * Math.cos(Math.toRadians(toLat))
                * Math.sin(dLon / 2)
                * Math.sin(dLon / 2);
    double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    return R * c;
  }

  private GHRouteDistances processRouteDetails(ResponsePath path) {
    PointList points = path.getPoints();
    Map<String, List<PathDetail>> details = path.getPathDetails();

    // Extract the specific detail lists
    List<PathDetail> classes = details.get("road_class");
    List<PathDetail> speeds = details.get("max_speed");
    List<PathDetail> environments = details.get("road_environment");

    double cityDist = 0;
    double ruralDist = 0;
    double motorwayDist = 0;

    // Cursors to track our position in the detail lists (Performance optimization)
    int classIdx = 0;
    int speedIdx = 0;
    int envIdx = 0;

    // 3. Iterate through every single segment of the route geometry (i -> i+1)
    for (int i = 0; i < points.size() - 1; i++) {

      double segmentDist =
          calcDist(
              points.getLat(i), points.getLon(i),
              points.getLat(i + 1), points.getLon(i + 1));

      // Update cursors to ensure they cover the current point 'i'
      // We ensure the current detail's 'last' index is greater than our current 'i'
      while (classIdx < classes.size() && classes.get(classIdx).getLast() <= i) classIdx++;
      while (speedIdx < speeds.size() && speeds.get(speedIdx).getLast() <= i) speedIdx++;
      while (envIdx < environments.size() && environments.get(envIdx).getLast() <= i) envIdx++;

      // Get the values active for this specific segment
      String roadClass = (String) classes.get(classIdx).getValue();
      String roadEnv = (String) environments.get(envIdx).getValue();

      // max_speed is sometimes null (if unknown in OSM), so we handle that safely
      Object speedObj = speeds.get(speedIdx).getValue();
      double maxSpeed = -1;
      if (speedObj != null) {
        // The API can return Integer or Double for numbers, safe parsing:
        maxSpeed = Double.parseDouble(speedObj.toString());
      }

      // 4. Advanced Categorization Logic
      if (isMotorway(roadClass)) {
        motorwayDist += segmentDist;
      } else if (isCity(roadClass, maxSpeed, roadEnv)) {
        cityDist += segmentDist;
      } else {
        // Default to Rural if not City or Motorway
        ruralDist += segmentDist;
      }
    }

    return new GHRouteDistances(cityDist / 1000, ruralDist / 1000, motorwayDist / 1000);
  }

  public List<NominatimGeocode> getGeocodeSearch(String address) {

    HttpUrl.Builder builder =
        Objects.requireNonNull(HttpUrl.parse(NOMINATIM_URL + "search")).newBuilder();
    builder.addQueryParameter("q", address);
    builder.addQueryParameter("format", "jsonv2");
    builder.addQueryParameter("addressdetails", "1");
    builder.addQueryParameter("accept-language", "sl");

    Request request =
        new Request.Builder()
            .url(builder.build())
            .addHeader("Referer", publicUrl)
            .addHeader("User-Agent", "autofueled/" + version)
            .build();

    try (Response response = client.newCall(request).execute();
        ResponseBody body = response.body()) {

      Gson gson = new Gson();
      NominatimGeocode[] nominatimGeocode = gson.fromJson(body.string(), NominatimGeocode[].class);

      return nominatimGeocode == null ? List.of() : List.of(nominatimGeocode);
    } catch (IOException e) {
      return null;
    }
  }

  @Deprecated()
  public List<GHGeocodingEntry> getGeocoding(String address) {

    GraphHopperGeocoding gh = prepareGH();

    GHGeocodingRequest request =
        new GHGeocodingRequest(false, null, address, "sl", 5, "default", -1);

    GHGeocodingResponse response = gh.geocode(request);

    return response.getHits();
  }

  @Deprecated()
  public List<GHGeocodingEntry> getReverseGeocoding(double lat, double lon) {

    GraphHopperGeocoding gh = prepareGH();

    GHGeocodingRequest request =
        new GHGeocodingRequest(
            true,
            new com.graphhopper.util.shapes.GHPoint(lat, lon),
            null,
            "sl",
            5,
            "nominatim",
            -1);

    GHGeocodingResponse response = gh.geocode(request);

    return response.getHits();
  }

  public NominatimGeocode getReverseGeocoding(String lat, String lon, String zoom) {

    HttpUrl.Builder builder =
        Objects.requireNonNull(HttpUrl.parse(NOMINATIM_URL + "reverse")).newBuilder();
    builder.addQueryParameter("lat", lat);
    builder.addQueryParameter("lon", lon);
    builder.addQueryParameter("zoom", zoom);
    builder.addQueryParameter("accept-language", "sl");
    builder.addQueryParameter("format", "jsonv2");

    Request request =
        new Request.Builder()
            .url(builder.build())
            .addHeader("Referer", publicUrl)
            .addHeader("User-Agent", "autofueled/" + version)
            .build();

    try (Response response = client.newCall(request).execute();
        ResponseBody body = response.body()) {

      Gson gson = new Gson();
      return gson.fromJson(body.string(), NominatimGeocode.class);
    } catch (IOException e) {
      return null;
    }
  }

  public List<GHRoute> postRouting(GHPoint from, GHPoint to, List<GHPoint> waypoints, Boolean omitMotorway) {
    GraphHopperWeb gh = new GraphHopperWeb();
    gh.setKey(this.apiKey);
    gh.setDownloader(
        new OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .build());

    GHRequest request = new GHRequest();

    // Add starting point
    request.addPoint(from);

    // Loop through and add all intermediate waypoints
    if (waypoints != null && !waypoints.isEmpty()) {
      for (GHPoint waypoint : waypoints) {
        System.out.println(waypoint.toString());
        request.addPoint(waypoint);
      }
    } else {
      request.setAlgorithm(Parameters.Algorithms.ALT_ROUTE);
      request.getHints().putObject(Parameters.Algorithms.AltRoute.MAX_PATHS, 5);
    }

    // Add final destination last
    request.addPoint(to)
        .putHint(CH.DISABLE, false)
        .putHint(Parameters.Routing.INSTRUCTIONS, false)
        .setProfile("car")
        .setPathDetails(List.of("road_class", "max_speed", "road_environment"));

    if (omitMotorway) {
      request.setSnapPreventions(List.of("ferry", "motorway"));
    } else {
      request.setSnapPreventions(List.of("ferry"));
    }

    GHResponse response = gh.route(request);
    List<GHRoute> routes = new ArrayList<>();

    if (response.hasErrors()) {
      System.out.println("Error: " + response.getErrors());
      return Collections.emptyList();
    }

    response
        .getAll()
        .forEach(
            responsePath -> {
              List<GHPoint> points = new ArrayList<>();

              responsePath
                  .getPoints()
                  .forEach(
                      ghPoint3D -> points.add(new GHPoint(ghPoint3D.getLat(), ghPoint3D.getLon())));

              GHRouteDistances routeDistances = processRouteDetails(responsePath);

              GHRoute route =
                  new GHRoute(
                      UUID.randomUUID(),
                      responsePath == response.getBest(),
                      routeDistances,
                      (int) Math.ceil(responsePath.getDistance() / 1000.0),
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
}
