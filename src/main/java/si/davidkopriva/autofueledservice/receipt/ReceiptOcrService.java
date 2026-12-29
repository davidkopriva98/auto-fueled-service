package si.davidkopriva.autofueledservice.receipt;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.util.Base64;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.apache.tika.mime.MimeTypeException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import si.davidkopriva.autofueledservice.helper.MimeDetector;
import si.davidkopriva.autofueledservice.map.MapService;
import si.davidkopriva.autofueledservice.map.entity.NominatimGeocode;
import si.davidkopriva.autofueledservice.minio.MinioService;
import si.davidkopriva.autofueledservice.petrolstation.PetrolStationRepository;
import si.davidkopriva.autofueledservice.petrolstation.entity.PetrolStationDto;
import si.davidkopriva.autofueledservice.petrolstation.entity.PetrolStationEntity;
import si.davidkopriva.autofueledservice.receipt.entity.ReceiptOcrResponseDto;

@Service
public class ReceiptOcrService {

  private static final Logger log = LoggerFactory.getLogger(ReceiptOcrService.class);
  private static final String DEFAULT_GEMINI_BASE_URL =
      "https://generativelanguage.googleapis.com/v1beta/models/";
  private static final MediaType JSON_MEDIA_TYPE = MediaType.get("application/json; charset=utf-8");
  private static final double MATH_MISMATCH_TOLERANCE = 0.05;

  private final MinioService minioService;
  private final PetrolStationRepository petrolStationRepository;
  private final MapService mapService;
  private final String geminiApiKey;
  private final String geminiModel;
  private final OkHttpClient okHttpClient;
  private final String geminiBaseUrl;
  private final Gson gson = new Gson();

  @Autowired
  public ReceiptOcrService(
      MinioService minioService,
      PetrolStationRepository petrolStationRepository,
      MapService mapService,
      @Value("${gemini.api-key:}") String geminiApiKey,
      @Value("${gemini.model:gemini-3.5-flash-lite}") String geminiModel) {
    this(
        minioService,
        petrolStationRepository,
        mapService,
        geminiApiKey,
        geminiModel,
        new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build(),
        DEFAULT_GEMINI_BASE_URL);
  }

  ReceiptOcrService(
      MinioService minioService,
      PetrolStationRepository petrolStationRepository,
      MapService mapService,
      String geminiApiKey,
      String geminiModel,
      OkHttpClient okHttpClient,
      String geminiBaseUrl) {
    this.minioService = minioService;
    this.petrolStationRepository = petrolStationRepository;
    this.mapService = mapService;
    this.geminiApiKey = geminiApiKey;
    this.geminiModel = geminiModel;
    this.okHttpClient = okHttpClient;
    this.geminiBaseUrl = geminiBaseUrl;
  }

  public ReceiptOcrResponseDto parseReceipt(MultipartFile file) {
    if (geminiApiKey == null || geminiApiKey.isBlank()) {
      throw new ResponseStatusException(
          HttpStatus.SERVICE_UNAVAILABLE, "Gemini API key is not configured.");
    }
    if (file == null || file.isEmpty()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Uploaded file is empty.");
    }

    byte[] bytes;
    try {
      bytes = file.getBytes();
    } catch (IOException e) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "Failed to read uploaded file.", e);
    }

    String mimeType = MimeDetector.detectMime(bytes);
    if (mimeType == null || !mimeType.startsWith("image/")) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Uploaded file must be an image.");
    }

    String extension;
    try {
      extension = MimeDetector.getExtensionType(mimeType);
    } catch (MimeTypeException e) {
      extension = ".jpg";
    }

    String receiptKey = null;
    try {
      receiptKey = minioService.uploadTemporaryReceipt(bytes, mimeType, extension);
    } catch (Exception e) {
      log.warn("Failed to upload temporary receipt image to storage: {}", e.getMessage());
    }

    List<PetrolStationEntity> stations = petrolStationRepository.findAll();
    String requestJson = buildGeminiRequestJson(bytes, mimeType, stations);
    String url = geminiBaseUrl + geminiModel + ":generateContent";

    Request request =
        new Request.Builder()
            .url(url)
            .addHeader("x-goog-api-key", geminiApiKey)
            .post(RequestBody.create(requestJson, JSON_MEDIA_TYPE))
            .build();

    ExtractedReceipt extracted;
    try (Response response = okHttpClient.newCall(request).execute();
        ResponseBody body = response.body()) {
      if (!response.isSuccessful() || body == null) {
        String errorBody = body != null ? body.string() : "";
        log.error("Gemini API error ({}): {}", response.code(), errorBody);
        throw new ResponseStatusException(
            HttpStatus.BAD_GATEWAY, "Failed to parse receipt with Gemini API.");
      }
      extracted = parseGeminiResponse(body.string());
    } catch (ResponseStatusException e) {
      throw e;
    } catch (Exception e) {
      log.error("Failed calling or parsing Gemini API response", e);
      throw new ResponseStatusException(
          HttpStatus.BAD_GATEWAY, "Failed to parse receipt with Gemini API.", e);
    }

    return buildResponse(extracted, stations, receiptKey);
  }

  private String buildGeminiRequestJson(
      byte[] imageBytes, String mimeType, List<PetrolStationEntity> stations) {
    String stationNames =
        stations.stream()
            .map(PetrolStationEntity::getBrand)
            .filter(name -> name != null && !name.isBlank())
            .distinct()
            .collect(Collectors.joining(", "));

    String prompt =
        "You are a fuel receipt OCR extractor. Read this receipt image and extract ONLY the fuel"
            + " line item (ignore coffee, snacks, food, drinks, vignettes, car wash, shopping"
            + " items, and other non-fuel products).\n"
            + "Rules:\n"
            + "- If multiple items appear on the receipt, totalPrice must be the total for the"
            + " fuel line item only.\n"
            + "- Normalize European decimal commas to dots (e.g. 1,489 -> 1.489).\n"
            + "- Return date as ISO-8601 local date-time (YYYY-MM-DDTHH:mm:ss, or YYYY-MM-DD if"
            + " time is not printed).\n"
            + "- Return null for any field that is missing or unreadable. Never guess values.\n"
            + "- For stationBrand, prefer matching one of these known petrol station names if"
            + " clearly recognized: ["
            + stationNames
            + "]. Otherwise return the station name printed on the receipt.\n"
            + "- Extract address as the full station street address, postal code, and city if visible (used for geocoding).\n"
            + "- Extract city as ONLY the city or town name where the station is located (no street name, house number, or postal code, e.g. \"Ljubljana\").\n"
            + "- Extract countryCode as a 2-letter uppercase ISO country code (e.g. SI, AT, HR, DE)"
            + " if clearly identifiable from the receipt.";

    JsonObject textPart = new JsonObject();
    textPart.addProperty("text", prompt);

    JsonObject inlineData = new JsonObject();
    inlineData.addProperty("mime_type", mimeType);
    inlineData.addProperty("data", Base64.getEncoder().encodeToString(imageBytes));

    JsonObject imagePart = new JsonObject();
    imagePart.add("inline_data", inlineData);

    JsonArray parts = new JsonArray();
    parts.add(textPart);
    parts.add(imagePart);

    JsonObject content = new JsonObject();
    content.add("parts", parts);

    JsonArray contents = new JsonArray();
    contents.add(content);

    JsonObject generationConfig = new JsonObject();
    generationConfig.addProperty("temperature", 0.0);
    generationConfig.addProperty("responseMimeType", "application/json");
    generationConfig.add("responseSchema", buildResponseSchema());

    JsonObject root = new JsonObject();
    root.add("contents", contents);
    root.add("generationConfig", generationConfig);

    return gson.toJson(root);
  }

  private JsonObject buildResponseSchema() {
    JsonObject properties = new JsonObject();
    properties.add("date", nullableSchema("STRING"));
    properties.add("litres", nullableSchema("NUMBER"));
    properties.add("pricePerLitre", nullableSchema("NUMBER"));
    properties.add("totalPrice", nullableSchema("NUMBER"));
    properties.add("stationBrand", nullableSchema("STRING"));
    properties.add("address", nullableSchema("STRING"));
    properties.add("city", nullableSchema("STRING"));
    properties.add("countryCode", nullableSchema("STRING"));

    JsonObject schema = new JsonObject();
    schema.addProperty("type", "OBJECT");
    schema.add("properties", properties);
    return schema;
  }

  private JsonObject nullableSchema(String type) {
    JsonObject field = new JsonObject();
    field.addProperty("type", type);
    field.addProperty("nullable", true);
    return field;
  }

  private ExtractedReceipt parseGeminiResponse(String responseJson) {
    JsonObject root = JsonParser.parseString(responseJson).getAsJsonObject();
    JsonArray candidates = root.getAsJsonArray("candidates");
    if (candidates == null || candidates.isEmpty()) {
      throw new IllegalStateException("Gemini response did not contain any candidates.");
    }
    JsonObject content = candidates.get(0).getAsJsonObject().getAsJsonObject("content");
    if (content == null) {
      throw new IllegalStateException("Gemini candidate did not contain content.");
    }
    JsonArray parts = content.getAsJsonArray("parts");
    if (parts == null || parts.isEmpty()) {
      throw new IllegalStateException("Gemini content did not contain any parts.");
    }

    String jsonText = null;
    for (JsonElement element : parts) {
      if (!element.isJsonObject()) {
        continue;
      }
      JsonObject part = element.getAsJsonObject();
      if (part.has("thought") && part.get("thought").getAsBoolean()) {
        continue;
      }
      if (part.has("text") && !part.get("text").isJsonNull()) {
        jsonText = part.get("text").getAsString();
        break;
      }
    }

    if (jsonText == null || jsonText.isBlank()) {
      throw new IllegalStateException("Gemini response did not contain text JSON.");
    }

    ExtractedReceipt extracted = gson.fromJson(jsonText, ExtractedReceipt.class);
    return extracted != null ? extracted : new ExtractedReceipt();
  }

  private ReceiptOcrResponseDto buildResponse(
      ExtractedReceipt extracted, List<PetrolStationEntity> stations, String receiptKey) {
    ReceiptOcrResponseDto dto = new ReceiptOcrResponseDto();
    dto.setReceiptKey(receiptKey);
    dto.setDate(blankToNull(extracted.date));
    dto.setLitres(extracted.litres);
    dto.setPricePerLitre(extracted.pricePerLitre);
    dto.setTotalPrice(extracted.totalPrice);

    String rawStationName = blankToNull(extracted.stationBrand);
    if (rawStationName != null) {
      dto.setRawStationName(rawStationName);
      PetrolStationEntity matched = matchPetrolStation(rawStationName, stations);
      if (matched != null) {
        dto.setPetrolStationDto(new PetrolStationDto(matched));
      }
    }

    String address = blankToNull(extracted.address);
    String city = blankToNull(extracted.city);
    if (city != null) {
      dto.setLocation(city);
    }

    boolean geocoded = false;
    if (address != null) {
      geocoded = geocodeAddress(address, dto);
    }
    if (!geocoded && city != null && !city.equalsIgnoreCase(address)) {
      geocodeAddress(city, dto);
    }

    String extractedCountry = blankToNull(extracted.countryCode);
    if (dto.getCountryCode() == null && extractedCountry != null && extractedCountry.length() == 2) {
      dto.setCountryCode(extractedCountry.toUpperCase(Locale.ROOT));
    }

    if (dto.getLitres() != null
        && dto.getPricePerLitre() != null
        && dto.getTotalPrice() != null
        && Math.abs(dto.getLitres() * dto.getPricePerLitre() - dto.getTotalPrice())
            > MATH_MISMATCH_TOLERANCE) {
      dto.getWarnings()
          .add("Izračunana cena (litri × cena/l) se ne ujema s skupnim zneskom na računu.");
    }
    if (dto.getLitres() == null) {
      dto.getWarnings().add("Količine litrov ni bilo mogoče prebrati z računa.");
    }
    if (dto.getDate() == null) {
      dto.getWarnings().add("Datuma ni bilo mogoče prebrati z računa.");
    }
    if (rawStationName != null && dto.getPetrolStationDto() == null) {
      dto.getWarnings()
          .add("Bencinski servis '" + rawStationName + "' ni bil najden med shranjenimi.");
    }

    return dto;
  }

  PetrolStationEntity matchPetrolStation(
      String rawStationName, List<PetrolStationEntity> stations) {
    if (rawStationName == null || rawStationName.isBlank() || stations == null || stations.isEmpty()) {
      return null;
    }
    String rawLower = rawStationName.trim().toLowerCase(Locale.ROOT);

    for (PetrolStationEntity station : stations) {
      if (station.getBrand() != null && station.getBrand().trim().toLowerCase(Locale.ROOT).equals(rawLower)) {
        return station;
      }
    }

    return stations.stream()
        .filter(station -> station.getBrand() != null && !station.getBrand().isBlank())
        .filter(
            station -> {
              String brandLower = station.getBrand().trim().toLowerCase(Locale.ROOT);
              return rawLower.contains(brandLower) || brandLower.contains(rawLower);
            })
        .max(Comparator.comparingInt(station -> station.getBrand().trim().length()))
        .orElse(null);
  }

  private boolean geocodeAddress(String query, ReceiptOcrResponseDto dto) {
    try {
      List<NominatimGeocode> hits = mapService.getGeocodeSearch(query);
      if (hits == null || hits.isEmpty()) {
        return false;
      }
      NominatimGeocode first = hits.get(0);
      boolean hasCoords = false;
      if (first.getLat() != null && first.getLon() != null) {
        dto.setLatitude(Double.parseDouble(first.getLat()));
        dto.setLongitude(Double.parseDouble(first.getLon()));
        hasCoords = true;
      }
      if (first.getAddress() != null) {
        String resolvedCity = resolveCityName(first.getAddress());
        if (resolvedCity != null) {
          dto.setLocation(resolvedCity);
        }
        if (first.getAddress().getCountryCode() != null) {
          String code = first.getAddress().getCountryCode().trim();
          if (!code.isEmpty()) {
            dto.setCountryCode(code.toUpperCase(Locale.ROOT));
          }
        }
      }
      return hasCoords;
    } catch (Exception e) {
      log.warn("Best-effort geocoding failed for address '{}': {}", query, e.getMessage());
      return false;
    }
  }

  private String resolveCityName(NominatimGeocode.Address address) {
    String[] candidates = {
      address.getCity(), address.getTown(), address.getVillage(), address.getMunicipality()
    };
    for (String candidate : candidates) {
      String cleaned = blankToNull(candidate);
      if (cleaned != null) {
        return cleaned;
      }
    }
    return null;
  }

  private String blankToNull(String value) {
    if (value == null) {
      return null;
    }
    String trimmed = value.trim();
    return trimmed.isEmpty() ? null : trimmed;
  }

  private static final class ExtractedReceipt {
    String date;
    Double litres;
    Double pricePerLitre;
    Double totalPrice;
    String stationBrand;
    String address;
    String city;
    String countryCode;
  }
}
