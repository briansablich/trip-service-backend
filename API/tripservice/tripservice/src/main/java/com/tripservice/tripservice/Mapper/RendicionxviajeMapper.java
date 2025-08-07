package com.tripservice.tripservice.Mapper;

import com.tripservice.tripservice.Dto.RendicionxviajeDto;
import com.tripservice.tripservice.Entity.Rendicionxviaje;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface RendicionxviajeMapper {
    Rendicionxviaje toEntity(RendicionxviajeDto rendicionxviajeDto);

    RendicionxviajeDto toDto(Rendicionxviaje rendicionxviaje);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Rendicionxviaje partialUpdate(RendicionxviajeDto rendicionxviajeDto, @MappingTarget Rendicionxviaje rendicionxviaje);
}