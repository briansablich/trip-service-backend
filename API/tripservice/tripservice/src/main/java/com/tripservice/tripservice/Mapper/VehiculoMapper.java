package com.tripservice.tripservice.Mapper;

import com.tripservice.tripservice.Dto.VehiculoDto;
import com.tripservice.tripservice.Entity.Vehiculo;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface VehiculoMapper {
    Vehiculo toEntity(VehiculoDto vehiculoDto);

    VehiculoDto toDto(Vehiculo vehiculo);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Vehiculo partialUpdate(VehiculoDto vehiculoDto, @MappingTarget Vehiculo vehiculo);
}