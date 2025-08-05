package com.tripservice.tripservice.Mapper;

import com.tripservice.tripservice.Dto.TiposVehiculoDto;
import com.tripservice.tripservice.Entity.TiposVehiculo;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TiposVehiculoMapper {
    TiposVehiculoDto toDto(TiposVehiculo tipoVehiculo);
}
