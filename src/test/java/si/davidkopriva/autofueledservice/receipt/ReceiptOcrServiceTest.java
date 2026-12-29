package si.davidkopriva.autofueledservice.receipt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.nio.charset.StandardCharsets;
import java.util.List;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;
import si.davidkopriva.autofueledservice.map.MapService;
import si.davidkopriva.autofueledservice.map.entity.NominatimGeocode;
import si.davidkopriva.autofueledservice.minio.MinioService;
import si.davidkopriva.autofueledservice.petrolstation.PetrolStationRepository;
import si.davidkopriva.autofueledservice.petrolstation.entity.PetrolStationEntity;
import si.davidkopriva.autofueledservice.receipt.entity.ReceiptOcrResponseDto;

class ReceiptOcrServiceTest {

  private static final byte[] VALID_PNG_BYTES =
      new byte[] {
        (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x00, 0x00, 0x00, 0x0D
      };

  private MinioService minioService;
  private PetrolStationRepository petrolStationRepository;
  private MapService mapService;
  private final Gson gson = new Gson();

  @BeforeEach
  void setUp() {
    minioService = mock(MinioService.class);
    petrolStationRepository = mock(PetrolStationRepository.class);
    mapService = mock(MapService.class);
  }

  private ReceiptOcrService createService(String apiKey, String geminiExtractedJson) {
    OkHttpClient stubClient =
        new OkHttpClient.Builder()
            .addInterceptor(
                chain ->
                    new Response.Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .body(
                            ResponseBody.create(
                                wrapGeminiResponse(geminiExtractedJson),
                                MediaType.get("application/json")))
                        .build())
            .build();
    return new ReceiptOcrService(
        minioService,
        petrolStationRepository,
        mapService,
        apiKey,
        "gemini-3.5-flash-lite",
        stubClient,
        "https://example.test/models/");
  }

  private String wrapGeminiResponse(String textJson) {
    JsonObject part = new JsonObject();
    part.addProperty("text", textJson);

    JsonArray parts = new JsonArray();
    parts.add(part);

    JsonObject content = new JsonObject();
    content.add("parts", parts);

    JsonObject candidate = new JsonObject();
    candidate.add("content", content);

    JsonArray candidates = new JsonArray();
    candidates.add(candidate);

    JsonObject root = new JsonObject();
    root.add("candidates", candidates);
    return gson.toJson(root);
  }

  private PetrolStationEntity station(long id, String brand) {
    PetrolStationEntity entity = new PetrolStationEntity();
    entity.setId(id);
    entity.setBrand(brand);
    return entity;
  }

  @Test
  void parseReceipt_blankApiKey_throwsServiceUnavailable() {
    ReceiptOcrService service = createService("   ", "{}");
    MockMultipartFile file =
        new MockMultipartFile("file", "receipt.png", "image/png", VALID_PNG_BYTES);

    ResponseStatusException ex =
        assertThrows(ResponseStatusException.class, () -> service.parseReceipt(file));
    assertEquals(HttpStatus.SERVICE_UNAVAILABLE, ex.getStatusCode());
  }

  @Test
  void parseReceipt_emptyFile_throwsBadRequest() {
    ReceiptOcrService service = createService("test-key", "{}");
    MockMultipartFile file = new MockMultipartFile("file", "empty.png", "image/png", new byte[0]);

    ResponseStatusException ex =
        assertThrows(ResponseStatusException.class, () -> service.parseReceipt(file));
    assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
  }

  @Test
  void parseReceipt_nonImageFile_throwsBadRequest() {
    ReceiptOcrService service = createService("test-key", "{}");
    MockMultipartFile file =
        new MockMultipartFile(
            "file", "notes.txt", "text/plain", "hello receipt".getBytes(StandardCharsets.UTF_8));

    ResponseStatusException ex =
        assertThrows(ResponseStatusException.class, () -> service.parseReceipt(file));
    assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
  }

  @Test
  void parseReceipt_happyPath_matchesStationGeocodesAndHasNoWarnings() throws Exception {
    when(minioService.uploadTemporaryReceipt(any(), anyString(), anyString()))
        .thenReturn("receipts/abc-123.png");
    when(petrolStationRepository.findAll())
        .thenReturn(List.of(station(1L, "OMV"), station(2L, "Petrol"), station(3L, "MOL")));

    NominatimGeocode.Address address = new NominatimGeocode.Address();
    address.setCountryCode("si");
    address.setCity("Ljubljana");
    NominatimGeocode geocode = new NominatimGeocode();
    geocode.setLat("46.056946");
    geocode.setLon("14.505751");
    geocode.setAddress(address);
    when(mapService.getGeocodeSearch("Dunajska cesta 50, Ljubljana")).thenReturn(List.of(geocode));

    String extracted =
        """
        {
          "date": "2026-12-28T10:15:00",
          "litres": 40.0,
          "pricePerLitre": 1.50,
          "totalPrice": 60.01,
          "stationBrand": "PETROL d.d.",
          "address": "Dunajska cesta 50, Ljubljana",
          "city": "Ljubljana",
          "countryCode": "SI"
        }
        """;

    ReceiptOcrService service = createService("test-key", extracted);
    MockMultipartFile file =
        new MockMultipartFile("file", "receipt.png", "image/png", VALID_PNG_BYTES);

    ReceiptOcrResponseDto result = service.parseReceipt(file);

    assertEquals("receipts/abc-123.png", result.getReceiptKey());
    assertEquals("2026-12-28T10:15:00", result.getDate());
    assertEquals(40.0, result.getLitres());
    assertEquals(1.50, result.getPricePerLitre());
    assertEquals(60.01, result.getTotalPrice());
    assertEquals("PETROL d.d.", result.getRawStationName());
    assertNotNull(result.getPetrolStationDto());
    assertEquals(2L, result.getPetrolStationDto().getId());
    assertEquals("Petrol", result.getPetrolStationDto().getBrand());
    assertEquals("Ljubljana", result.getLocation());
    assertEquals(46.056946, result.getLatitude());
    assertEquals(14.505751, result.getLongitude());
    assertEquals("SI", result.getCountryCode());
    assertTrue(result.getWarnings().isEmpty());
    verify(mapService).getGeocodeSearch("Dunajska cesta 50, Ljubljana");
    verify(minioService).uploadTemporaryReceipt(any(), anyString(), anyString());
  }

  @Test
  void parseReceipt_mathMismatch_addsWarning() throws Exception {
    when(minioService.uploadTemporaryReceipt(any(), anyString(), anyString()))
        .thenReturn("receipts/mismatch.png");
    when(petrolStationRepository.findAll()).thenReturn(List.of(station(1L, "Petrol")));

    String extracted =
        """
        {
          "date": "2026-12-28T10:15:00",
          "litres": 40.0,
          "pricePerLitre": 1.50,
          "totalPrice": 65.00,
          "stationBrand": "Petrol"
        }
        """;

    ReceiptOcrService service = createService("test-key", extracted);
    MockMultipartFile file =
        new MockMultipartFile("file", "receipt.png", "image/png", VALID_PNG_BYTES);

    ReceiptOcrResponseDto result = service.parseReceipt(file);

    assertEquals(1, result.getWarnings().size());
    assertTrue(result.getWarnings().get(0).contains("ne ujema"));
  }

  @Test
  void parseReceipt_missingFieldsAndUnknownStation_addsWarnings() throws Exception {
    when(minioService.uploadTemporaryReceipt(any(), anyString(), anyString()))
        .thenReturn("receipts/partial.png");
    when(petrolStationRepository.findAll()).thenReturn(List.of(station(1L, "Petrol")));

    String extracted =
        """
        {
          "date": null,
          "litres": null,
          "pricePerLitre": 1.50,
          "totalPrice": 40.0,
          "stationBrand": "Unknown Pump",
          "countryCode": "at"
        }
        """;

    ReceiptOcrService service = createService("test-key", extracted);
    MockMultipartFile file =
        new MockMultipartFile("file", "receipt.png", "image/png", VALID_PNG_BYTES);

    ReceiptOcrResponseDto result = service.parseReceipt(file);

    assertNull(result.getPetrolStationDto());
    assertEquals("Unknown Pump", result.getRawStationName());
    assertEquals("AT", result.getCountryCode());
    assertEquals(3, result.getWarnings().size());
    assertTrue(result.getWarnings().stream().anyMatch(w -> w.contains("Količine litrov")));
    assertTrue(result.getWarnings().stream().anyMatch(w -> w.contains("Datuma")));
    assertTrue(result.getWarnings().stream().anyMatch(w -> w.contains("Unknown Pump")));
  }

  @Test
  void parseReceipt_storageAndGeocodingFailures_stillReturnsParsedData() throws Exception {
    when(minioService.uploadTemporaryReceipt(any(), anyString(), anyString()))
        .thenThrow(new RuntimeException("Silo unavailable"));
    when(petrolStationRepository.findAll()).thenReturn(List.of(station(1L, "Shell")));
    when(mapService.getGeocodeSearch(anyString()))
        .thenThrow(new RuntimeException("Nominatim down"));

    String extracted =
        """
        {
          "date": "2026-12-28T09:00:00",
          "litres": 20.0,
          "pricePerLitre": 1.60,
          "totalPrice": 32.00,
          "stationBrand": "Shell",
          "address": "Celovška cesta 1, Ljubljana",
          "city": "Ljubljana",
          "countryCode": "si"
        }
        """;

    ReceiptOcrService service = createService("test-key", extracted);
    MockMultipartFile file =
        new MockMultipartFile("file", "receipt.png", "image/png", VALID_PNG_BYTES);

    ReceiptOcrResponseDto result = service.parseReceipt(file);

    assertNull(result.getReceiptKey());
    assertEquals(20.0, result.getLitres());
    assertEquals(1.60, result.getPricePerLitre());
    assertEquals(32.00, result.getTotalPrice());
    assertEquals("Ljubljana", result.getLocation());
    assertNull(result.getLatitude());
    assertNull(result.getLongitude());
    assertEquals("SI", result.getCountryCode());
    assertTrue(result.getWarnings().isEmpty());
  }

  @Test
  void parseReceipt_nullCity_usesTownFromNominatimGeocode() throws Exception {
    when(minioService.uploadTemporaryReceipt(any(), anyString(), anyString()))
        .thenReturn("receipts/kranj.png");
    when(petrolStationRepository.findAll()).thenReturn(List.of(station(1L, "Petrol")));

    NominatimGeocode.Address address = new NominatimGeocode.Address();
    address.setCountryCode("si");
    address.setTown("Kranj");
    NominatimGeocode geocode = new NominatimGeocode();
    geocode.setLat("46.23887");
    geocode.setLon("14.35561");
    geocode.setAddress(address);
    when(mapService.getGeocodeSearch("Bleiweisova cesta 20, 4000 Kranj"))
        .thenReturn(List.of(geocode));

    String extracted =
        """
        {
          "date": "2026-12-28T11:00:00",
          "litres": 30.0,
          "pricePerLitre": 1.50,
          "totalPrice": 45.00,
          "stationBrand": "Petrol",
          "address": "Bleiweisova cesta 20, 4000 Kranj",
          "city": null,
          "countryCode": "SI"
        }
        """;

    ReceiptOcrService service = createService("test-key", extracted);
    MockMultipartFile file =
        new MockMultipartFile("file", "receipt.png", "image/png", VALID_PNG_BYTES);

    ReceiptOcrResponseDto result = service.parseReceipt(file);

    assertEquals("Kranj", result.getLocation());
    assertEquals(46.23887, result.getLatitude());
    assertEquals(14.35561, result.getLongitude());
    assertEquals("SI", result.getCountryCode());
    assertTrue(result.getWarnings().isEmpty());
  }
}
