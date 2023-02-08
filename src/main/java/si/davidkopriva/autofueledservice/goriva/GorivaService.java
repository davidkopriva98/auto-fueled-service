package si.davidkopriva.autofueledservice.goriva;

import com.google.gson.Gson;
import org.springframework.stereotype.Service;
import si.davidkopriva.autofueledservice.goriva.entity.FuelPrices;
import si.davidkopriva.autofueledservice.goriva.entity.GorivaPrices;
import si.davidkopriva.autofueledservice.goriva.entity.GorivaResponse;
import si.davidkopriva.autofueledservice.goriva.entity.GorivaStation;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class GorivaService {

  public List<FuelPrices> getFuelPrice(double lat, double lng, int radius)
      throws IOException, InterruptedException {

    String url =
        String.format(
            "https://goriva.si/api/v1/search/?position=%f,%f&radius=%d&name=&o=&timestamp=%d",
            lat, lng, radius, Instant.now().toEpochMilli());
    URI uri = URI.create(url);

    HttpClient client = HttpClient.newHttpClient();
    HttpRequest request = HttpRequest.newBuilder().uri(uri).GET().build();

    HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

    Gson gson = new Gson();
    GorivaResponse goriva = gson.fromJson(response.body(), GorivaResponse.class);

    if (goriva.getResults().length > 0) {

      List<FuelPrices> fuelPrices = new ArrayList<>();

      for (GorivaStation station : goriva.getResults()) {
        GorivaPrices prices = station.getPrices();
        fuelPrices.add(
            new FuelPrices(
                prices.getPetrol95(),
                prices.getPetrol98(),
                prices.getPetrol100(),
                prices.getDizel(),
                prices.getDizelPremium(),
                prices.getAvtoplinLPG(),
                station.getName()));
      }
      return fuelPrices;
    } else {
      return null;
    }
  }
}
