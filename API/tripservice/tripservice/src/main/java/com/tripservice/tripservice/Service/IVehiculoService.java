package com.tripservice.tripservice.Service;

import com.tripservice.tripservice.Entity.TiposVehiculo;
import com.tripservice.tripservice.Entity.Vehiculo;

import java.util.List;

public interface IVehiculoService { Vehiculo findById(int id);
     Vehiculo findByPatente(String patente);
     boolean deleteById(int id);
     boolean deleteByPatente(String patente);
     List<Vehiculo> findAll();
     List<Vehiculo> findByTipoVehiculo(TiposVehiculo tiposVehiculo);
}
