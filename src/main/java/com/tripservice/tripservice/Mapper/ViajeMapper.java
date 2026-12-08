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

    @AfterMapping
    default void linkDomiciliosxviajes(@MappingTarget Viaje viaje) {
        viaje.getDomiciliosxviajes().forEach(domiciliosxviaje -> domiciliosxviaje.setViaje(viaje));
    }

    ViajeDto toDto(Viaje viaje);

    // La agencia no sale del pedido: la pone Hibernate con la del usuario (D1).
    @Mapping(target = "idsistema", ignore = true)
    @Mapping(target = "agencia", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Viaje partialUpdate(ViajeDto viajeDto, @MappingTarget Viaje viaje);
}