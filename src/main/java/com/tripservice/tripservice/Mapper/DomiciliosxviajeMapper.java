package com.tripservice.tripservice.Mapper;

import com.tripservice.tripservice.Dto.DomiciliosxviajeDto;
import com.tripservice.tripservice.Entity.Domiciliosxviaje;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface DomiciliosxviajeMapper {
    Domiciliosxviaje toEntity(DomiciliosxviajeDto domiciliosxviajeDto);

    DomiciliosxviajeDto toDto(Domiciliosxviaje domiciliosxviaje);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Domiciliosxviaje partialUpdate(DomiciliosxviajeDto domiciliosxviajeDto, @MappingTarget Domiciliosxviaje domiciliosxviaje);
}