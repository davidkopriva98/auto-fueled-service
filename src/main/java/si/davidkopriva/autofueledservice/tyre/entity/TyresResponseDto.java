package si.davidkopriva.autofueledservice.tyre.entity;

import java.util.List;

public record TyresResponseDto(List<TyreDto> active, List<TyreDto> retired) {
}
