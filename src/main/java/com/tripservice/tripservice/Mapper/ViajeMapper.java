package com.tripservice.tripservice.Mapper;

import com.tripservice.tripservice.Dto.ViajeDto;
import com.tripservice.tripservice.Entity.Viaje;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface ViajeMapper {
    Viaje toEntity(ViajeDto viajeDto);

    @AfterMapping
    default void linkDomiciliosxviajes(@MappingTarget Viaje viaje) {
        viaje.getDomiciliosxviajes().forEach(domiciliosxviaje -> domiciliosxviaje.setViaje(viaje));
    }

    ViajeDto toDto(Viaje viaje);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Viaje partialUpdate(ViajeDto viajeDto, @MappingTarget Viaje viaje);
}