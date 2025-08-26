package com.tripservice.tripservice.Service.Vehiculo;

import com.tripservice.tripservice.Dto.VehiculoDto;
import com.tripservice.tripservice.Entity.TiposVehiculo;

import java.util.List;

public interface IVehiculoService {
     VehiculoDto findById(Integer id);
     VehiculoDto findByPatente(String patente);
     boolean deleteById(Integer id);
     boolean deleteByPatente(String patente);
     List<VehiculoDto> findAll();
     List<VehiculoDto> findByTipoVehiculo(TiposVehiculo tiposVehiculo);
}
