package si.davidkopriva.autofueledservice.goriva.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GorivaStation {

  int pk;
  int franchise;
  String name;
  String address;
  double lat;
  double lng;
  GorivaPrices prices;
  double distance;
  String direction;
  String open_hours;
  String zip_code;
}
