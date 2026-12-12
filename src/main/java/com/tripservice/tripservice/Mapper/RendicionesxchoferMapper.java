package com.tripservice.tripservice.Mapper;

import com.tripservice.tripservice.Dto.RendicionesxchoferDto;
import com.tripservice.tripservice.Entity.Rendicionesxchofer;
import com.tripservice.tripservice.Entity.Rendicionxviaje;
import com.tripservice.tripservice.Entity.Viaje;
import org.mapstruct.*;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING,
        uses = ResumenMapper.class)
public interface RendicionesxchoferMapper {

    @Mapping(target = "rendicionxviajes", ignore = true)
    // La agencia no sale del pedido: la pone Hibernate con la del usuario (D1).
    @Mapping(target = "idsistema", ignore = true)
    @Mapping(target = "agencia", ignore = true)
    Rendicionesxchofer toEntity(RendicionesxchoferDto rendicionesxchoferDto);

    @Mapping(target = "viajesIds", expression = "java(mapRendicionesToIds(rendicionesxchofer.getRendicionxviajes()))")
    RendicionesxchoferDto toDto(Rendicionesxchofer rendicionesxchofer);

    default List<Long> mapRendicionesToIds(Set<Rendicionxviaje> nexos) {
        if (nexos == null) return null;
        return nexos.stream()
                .map(Rendicionxviaje::getViajes)
                // Orden cronológico por fecha del viaje, con desempate por id (P7)
                .sorted(Comparator.comparing(Viaje::getFecha, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(Viaje::getHoraBusqueda, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(Viaje::getId))
                .map(Viaje::getId)
                .collect(Collectors.toList());
    }

    // La agencia no sale del pedido: la pone Hibernate con la del usuario (D1).
    @Mapping(target = "idsistema", ignore = true)
    @Mapping(target = "agencia", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Rendicionesxchofer partialUpdate(RendicionesxchoferDto rendicionesxchoferDto, @MappingTarget Rendicionesxchofer rendicionesxchofer);
}