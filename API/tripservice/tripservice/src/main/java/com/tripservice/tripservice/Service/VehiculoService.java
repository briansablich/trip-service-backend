package com.tripservice.tripservice.Service;

import com.tripservice.tripservice.Entity.TiposVehiculo;
import com.tripservice.tripservice.Entity.Vehiculo;
import com.tripservice.tripservice.Repository.VehiculoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
class VehiculoService implements IVehiculoService{

    @Autowired
    private final VehiculoRepository vehiculoRepository;

    VehiculoService(VehiculoRepository vehiculoRepository) {
        this.vehiculoRepository = vehiculoRepository;
    }

    @Override
    public Vehiculo findById(int id) {
        return this.vehiculoRepository.findById(id).orElse(null);
    }

    @Override
    public Vehiculo findByPatente(String patente) {
        return this.vehiculoRepository.findByPatente(patente);
    }

    @Override
    public boolean deleteById(int id) {
        if (this.vehiculoRepository.existsById(id)) {
            this.vehiculoRepository.deleteById(id);
            return true;
        }
        return false;
    }

    @Override
    public boolean deleteByPatente(String patente) {
        if (this.vehiculoRepository.existsVehiculoByPatente(patente)) {
            this.vehiculoRepository.deleteByPatente(patente);
            return true;
        }
        return false;
    }

    @Override
    public List<Vehiculo> findAll() {
        return this.vehiculoRepository.findAll();
    }

    @Override
    public List<Vehiculo> findByTipoVehiculo(TiposVehiculo tiposVehiculo) {
        return this.vehiculoRepository.findByTipo(tiposVehiculo);
    }
}
