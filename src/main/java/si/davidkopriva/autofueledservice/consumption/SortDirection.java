package si.davidkopriva.autofueledservice.consumption;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum SortDirection {
    @JsonProperty("ASCENDING")
    ASCENDING,
    @JsonProperty("DESCENDING")
    DESCENDING
}
