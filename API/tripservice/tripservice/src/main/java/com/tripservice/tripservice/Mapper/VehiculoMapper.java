package com.tripservice.tripservice.Mapper;

import com.tripservice.tripservice.Dto.VehiculoDto;
import com.tripservice.tripservice.Entity.Vehiculo;

import java.util.ArrayList;
import java.util.List;

public class VehiculoMapper {

    public static VehiculoDto toDto (Vehiculo vehiculo){
        VehiculoDto dto = new VehiculoDto();
        dto.setId(vehiculo.getId());
        dto.setTipo(TiposVehiculoMapper.toDto(vehiculo.getTipo()));
        dto.setModelo(vehiculo.getModelo());
        dto.setPatente(vehiculo.getPatente());
        dto.setTaxi(vehiculo.getTaxi());
        dto.setEstado(vehiculo.getEstado());
        dto.setNombremodelo(vehiculo.getNombremodelo());
        dto.setMarca(vehiculo.getMarca());
        return dto;
    }

    public static List<VehiculoDto> toListDto (List<Vehiculo> list){
        List<VehiculoDto> listDto = new ArrayList<>();
        list.forEach(v->{listDto.add(toDto(v));});
        return listDto;
    }
}
