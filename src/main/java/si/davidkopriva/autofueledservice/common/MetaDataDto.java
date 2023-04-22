package si.davidkopriva.autofueledservice.common;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MetaDataDto {
    protected String createdBy;
    protected String modifiedBy;
    protected String createdAt;
    protected String modifiedAt;
}
