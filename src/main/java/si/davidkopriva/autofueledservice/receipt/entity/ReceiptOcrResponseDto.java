package si.davidkopriva.autofueledservice.receipt.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import si.davidkopriva.autofueledservice.petrolstation.entity.PetrolStationDto;

@Getter
@Setter
@NoArgsConstructor
@JsonInclude(Include.NON_NULL)
public class ReceiptOcrResponseDto {

  private String date;
  private Double litres;
  private Double pricePerLitre;
  private Double totalPrice;
  private String location;
  private Double latitude;
  private Double longitude;
  private String countryCode;
  private PetrolStationDto petrolStationDto;
  private String rawStationName;
  private String receiptKey;
  private List<String> warnings = new ArrayList<>();
}
