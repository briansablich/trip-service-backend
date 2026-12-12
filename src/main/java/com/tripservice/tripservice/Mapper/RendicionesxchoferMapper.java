package com.tripservice.tripservice.Mapper;

import com.tripservice.tripservice.Dto.RendicionesxchoferDto;
import com.tripservice.tripservice.Dto.UsuarioResumenDto;
import com.tripservice.tripservice.Entity.Movimiento;
import com.tripservice.tripservice.Entity.Rendicionesxchofer;
import com.tripservice.tripservice.Entity.Rendicionxviaje;
import com.tripservice.tripservice.Entity.Usuario;
import com.tripservice.tripservice.Entity.Viaje;
import org.mapstruct.*;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING,
        uses = ResumenMapper.class)
public interface RendicionesxchoferMapper {

    // Las rendiciones no se arman desde el pedido: las crea RendicionService (D36).

    @Mapping(target = "viajesIds", expression = "java(mapRendicionesToIds(rendicionesxchofer.getRendicionxviajes()))")
    @Mapping(target = "fecha", source = "fechaHoraCreacion")
    @Mapping(target = "movimientosIds", expression = "java(idsDeMovimientos(rendicionesxchofer.getMovimientos()))")
    RendicionesxchoferDto toDto(Rendicionesxchofer rendicionesxchofer);

    default List<Long> idsDeMovimientos(Set<Movimiento> movimientos) {
        return movimientos == null ? List.of() : movimientos.stream().map(Movimiento::getId).sorted().toList();
    }

    default UsuarioResumenDto autor(Usuario usuario) {
        return usuario == null ? null : new UsuarioResumenDto(usuario.getId(), usuario.getEmail());
    }

    default List<Long> mapRendicionesToIds(Set<Rendicionxviaje> nexos) {
        if (nexos == null) return null;
        return nexos.stream()
                .map(Rendicionxviaje::getViaje)
                // Orden cronológico por fecha del viaje, con desempate por id (P7)
                .sorted(Comparator.comparing(Viaje::getFecha, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(Viaje::getHoraBusqueda, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(Viaje::getId))
                .map(Viaje::getId)
                .collect(Collectors.toList());
    }

}