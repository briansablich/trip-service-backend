package com.tripservice.tripservice.Service.Vehiculo;

import com.tripservice.tripservice.Dto.VehiculoDto;
import com.tripservice.tripservice.Entity.TiposVehiculo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface IVehiculoService {
     VehiculoDto findById(Integer id);
     VehiculoDto findByPatente(String patente);
     Boolean deleteById(Integer id);
     Boolean deleteByPatente(String patente);
     Page<VehiculoDto> findPage(Pageable pageable);
     List<VehiculoDto> findByTipoVehiculo(TiposVehiculo tiposVehiculo);
     Boolean save(VehiculoDto vehiculoDto);
}
