package si.davidkopriva.autofueledservice.tyre.tyre.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import java.util.List;

@JsonInclude(Include.NON_NULL)
public record TyresResponseDto(List<TyreDto> active, List<TyreDto> retired) {}
