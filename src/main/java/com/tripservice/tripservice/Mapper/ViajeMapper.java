package com.tripservice.tripservice.Mapper;

import com.tripservice.tripservice.Dto.TramoDto;
import com.tripservice.tripservice.Dto.ViajeDto;
import com.tripservice.tripservice.Entity.Tramo;
import com.tripservice.tripservice.Entity.TramoId;
import com.tripservice.tripservice.Entity.Viaje;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING,
        uses = ResumenMapper.class)
public interface ViajeMapper {
    // La agencia no sale del pedido: la pone Hibernate con la del usuario (D1).
    @Mapping(target = "idsistema", ignore = true)
    @Mapping(target = "agencia", ignore = true)
    Viaje toEntity(ViajeDto viajeDto);

    /** Un pedido sin {@code domiciliosxviajes} es válido (alta rápida, V16). */
    @AfterMapping
    default void linkDomiciliosxviajes(@MappingTarget Viaje viaje) {
        if (viaje.getDomiciliosxviajes() == null) {
            viaje.setDomiciliosxviajes(new java.util.LinkedHashSet<>());
        }
        viaje.getDomiciliosxviajes().forEach(domiciliosxviaje -> {
            domiciliosxviaje.setViaje(viaje);
            // Con el id completo, al editar se actualiza la dirección guardada de ese orden.
            if (domiciliosxviaje.getId() != null) {
                domiciliosxviaje.getId().setViaje(viaje.getId());
            }
        });
        if (viaje.getTramos() == null) {
            viaje.setTramos(new java.util.ArrayList<>());
        }
        // Igual que las direcciones: con el id completo, al editar se actualiza el tramo de ese orden.
        viaje.getTramos().forEach(tramo -> {
            tramo.setViaje(viaje);
            tramo.getId().setViaje(viaje.getId());
        });
    }

    @Mapping(target = "rendido", expression = "java(estaRendido(viaje))")
    ViajeDto toDto(Viaje viaje);

    /** Rendido: todos los choferes de sus tramos ya rindieron su parte (D36). */
    default boolean estaRendido(Viaje viaje) {
        java.util.Set<Integer> choferes = viaje.getTramos().stream()
                .filter(t -> t.getChofer() != null)
                .map(t -> t.getChofer().getId())
                .collect(java.util.stream.Collectors.toSet());
        java.util.Set<Integer> rendidos = viaje.getRendiciones().stream()
                .filter(r -> r.esVigente())
                .map(r -> r.getId().getChofer())
                .collect(java.util.stream.Collectors.toSet());
        return !choferes.isEmpty() && rendidos.containsAll(choferes);
    }

    @Mapping(target = "orden", source = "id.orden")
    TramoDto toDto(Tramo tramo);

    @Mapping(target = "id", expression = "java(nuevoId(tramoDto.getOrden()))")
    @Mapping(target = "viaje", ignore = true)
    Tramo toEntity(TramoDto tramoDto);

    default TramoId nuevoId(Short orden) {
        TramoId id = new TramoId();
        id.setOrden(orden);
        return id;
    }

    // La agencia no sale del pedido: la pone Hibernate con la del usuario (D1).
    @Mapping(target = "idsistema", ignore = true)
    @Mapping(target = "agencia", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Viaje partialUpdate(ViajeDto viajeDto, @MappingTarget Viaje viaje);
}