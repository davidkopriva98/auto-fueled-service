package si.davidkopriva.autofueledservice.map.entity;

import com.google.gson.annotations.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public final class NominatimGeocode {
  private String lat;
  private String lon;
  private String name;

  @SerializedName("display_name")
  private String displayName;

  @SerializedName("address")
  private Address address;

  @Getter
  @Setter
  @NoArgsConstructor
  public static class Address {
    private String country;
    private String city;
    private String town;
    private String village;
    private String municipality;

    @SerializedName("country_code")
    private String countryCode;
  }
}
