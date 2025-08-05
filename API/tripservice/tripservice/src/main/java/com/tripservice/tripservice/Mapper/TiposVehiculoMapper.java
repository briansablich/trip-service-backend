package com.tripservice.tripservice.Mapper;

import com.tripservice.tripservice.Dto.TiposVehiculoDto;
import com.tripservice.tripservice.Entity.TiposVehiculo;

public class TiposVehiculoMapper {
    public static TiposVehiculoDto toDto(TiposVehiculo obj) {
        TiposVehiculoDto dto = new TiposVehiculoDto();
        dto.setId(obj.getId());
        dto.setTipo(obj.getTipo());
        dto.setCantAsientos(obj.getCantAsientos());
        return dto;
    }
}
