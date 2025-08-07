package com.tripservice.tripservice.Mapper;

import com.tripservice.tripservice.Dto.TiposVehiculoDto;
import com.tripservice.tripservice.Entity.TiposVehiculo;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface TiposVehiculoMapper {
    TiposVehiculo toEntity(TiposVehiculoDto tiposVehiculoDto);

    TiposVehiculoDto toDto(TiposVehiculo tiposVehiculo);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    TiposVehiculo partialUpdate(TiposVehiculoDto tiposVehiculoDto, @MappingTarget TiposVehiculo tiposVehiculo);
}