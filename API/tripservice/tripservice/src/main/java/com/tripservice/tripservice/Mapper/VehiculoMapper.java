package com.tripservice.tripservice.Mapper;

import com.tripservice.tripservice.Dto.VehiculoDto;
import com.tripservice.tripservice.Entity.Vehiculo;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring", uses = {TiposVehiculoMapper.class})
public interface VehiculoMapper {
    VehiculoDto vehiculoToVehiculoDto(Vehiculo vehiculo);
    List<VehiculoDto>  vehiculoToVehiculoDto(List<Vehiculo> list);

}
