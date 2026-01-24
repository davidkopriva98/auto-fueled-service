package si.davidkopriva.autofueledservice.helper;

import com.graphhopper.util.shapes.GHPoint;
import java.util.ArrayList;
import java.util.List;

public class PolylineUtils {

  private PolylineUtils() {}

  /**
   * Decodes an encoded polyline string back into a list of GHPoints.
   */
  public static List<GHPoint> decodePolyline(String encoded) {
    List<GHPoint> poly = new ArrayList<>();
    if (encoded == null || encoded.isEmpty()) {
      return poly;
    }

    int index = 0;
    int len = encoded.length();
    int lat = 0;
    int lng = 0;

    while (index < len) {
      int b;
      int shift = 0;
      int result = 0;
      do {
        b = encoded.charAt(index++) - 63;
        result |= (b & 0x1f) << shift;
        shift += 5;
      } while (b >= 0x20);
      int dlat = ((result & 1) != 0 ? ~(result >> 1) : (result >> 1));
      lat += dlat;

      shift = 0;
      result = 0;
      do {
        b = encoded.charAt(index++) - 63;
        result |= (b & 0x1f) << shift;
        shift += 5;
      } while (b >= 0x20);
      int dlng = ((result & 1) != 0 ? ~(result >> 1) : (result >> 1));
      lng += dlng;

      poly.add(new GHPoint(lat / 1e5, lng / 1e5));
    }

    return poly;
  }

  /**
   * Encodes a list of GHPoints into a polyline string.
   */
  public static String encodePolyline(List<GHPoint> points) {
    if (points == null) {
      return null;
    }
    StringBuilder encoded = new StringBuilder();
    int prevLat = 0;
    int prevLng = 0;

    for (GHPoint point : points) {
      int lat = (int) Math.round(point.getLat() * 1e5);
      int lng = (int) Math.round(point.getLon() * 1e5);

      encodeValue(encoded, lat - prevLat);
      encodeValue(encoded, lng - prevLng);

      prevLat = lat;
      prevLng = lng;
    }
    return encoded.toString();
  }

  private static void encodeValue(StringBuilder encoded, int value) {
    value = value < 0 ? ~(value << 1) : (value << 1);
    while (value >= 0x20) {
      encoded.append((char) ((0x20 | (value & 0x1f)) + 63));
      value >>= 5;
    }
    encoded.append((char) (value + 63));
  }
}

