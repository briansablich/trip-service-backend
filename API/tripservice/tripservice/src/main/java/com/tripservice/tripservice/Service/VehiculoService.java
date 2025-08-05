package com.tripservice.tripservice.Service;

import com.tripservice.tripservice.Dto.VehiculoDto;
import com.tripservice.tripservice.Entity.TiposVehiculo;
import com.tripservice.tripservice.Entity.Vehiculo;
import com.tripservice.tripservice.Mapper.VehiculoMapper;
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
    public VehiculoDto findById(int id) {
        Vehiculo v = vehiculoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vehiculo no encontrado"));
        return VehiculoMapper.toDto(v);
    }

    @Override
    public VehiculoDto findByPatente(String patente) {
        Vehiculo v = vehiculoRepository.findByPatente(patente);
        return VehiculoMapper.toDto(v);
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
    public List<VehiculoDto> findAll() {
        List<Vehiculo> list = this.vehiculoRepository.findAll();
        return VehiculoMapper.toListDto(list);
    }

    @Override
    public List<VehiculoDto> findByTipoVehiculo(TiposVehiculo tiposVehiculo) {
        List<Vehiculo> list = this.vehiculoRepository.findByTipo(tiposVehiculo);
        return VehiculoMapper.toListDto(list);
    }
}
