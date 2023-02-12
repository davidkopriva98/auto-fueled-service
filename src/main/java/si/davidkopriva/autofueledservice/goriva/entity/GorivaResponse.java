package si.davidkopriva.autofueledservice.goriva.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GorivaResponse {
  int count;
  GorivaStation[] results;
  GorivaPosition position;
}
