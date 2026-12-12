package com.tripservice.tripservice.Mapper;

import com.tripservice.tripservice.Dto.ViajeDto;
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
    }

    @Mapping(target = "rendido", expression = "java(viaje.getRendicionxviaje() != null)")
    ViajeDto toDto(Viaje viaje);

    // La agencia no sale del pedido: la pone Hibernate con la del usuario (D1).
    @Mapping(target = "idsistema", ignore = true)
    @Mapping(target = "agencia", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Viaje partialUpdate(ViajeDto viajeDto, @MappingTarget Viaje viaje);
}