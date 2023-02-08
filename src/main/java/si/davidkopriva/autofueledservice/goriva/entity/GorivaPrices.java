package si.davidkopriva.autofueledservice.goriva.entity;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GorivaPrices {
  @SerializedName("95")
  Double petrol95;

  Double dizel;

  @SerializedName("98")
  Double petrol98;

  @SerializedName("100")
  Double petrol100;

  @SerializedName("dizel-premium")
  Double dizelPremium;

  @SerializedName("avtoplin-lpg")
  Double avtoplinLPG;

  Double KOEL;
}
