package com.tripservice.tripservice.Service.Vehiculo;

import com.tripservice.tripservice.Repository.ChoferRepository;
import com.tripservice.tripservice.Config.Permisos;
import com.tripservice.tripservice.Service.Comun.VerificadorDeAgencia;
import com.tripservice.tripservice.Exception.ResourceNotFoundException;
import com.tripservice.tripservice.Dto.VehiculoDto;
import com.tripservice.tripservice.Entity.TiposVehiculo;
import com.tripservice.tripservice.Entity.Vehiculo;
import com.tripservice.tripservice.Mapper.VehiculoMapper;
import com.tripservice.tripservice.Repository.VehiculoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
class VehiculoService implements IVehiculoService{

    private final ChoferRepository choferRepository;

    private final Permisos permisos;

    private final VerificadorDeAgencia verificador;

    private final VehiculoRepository vehiculoRepository;
    private final VehiculoMapper vehiculoMapper;

    @Autowired
    VehiculoService(VehiculoRepository vehiculoRepository, VehiculoMapper vehiculoMapper, VerificadorDeAgencia verificador, Permisos permisos, ChoferRepository choferRepository) {
        this.choferRepository = choferRepository;
        this.permisos = permisos;
        this.verificador = verificador;
        this.vehiculoMapper = vehiculoMapper;
        this.vehiculoRepository = vehiculoRepository;
    }

    @Override
    public VehiculoDto findById(Integer id) {
        // El chofer solo ve el vehículo de su ficha; otro, como si no existiera.
        Vehiculo v = vehiculoRepository.findById(id)
                .filter(this::puedeVer)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el vehículo con el id: " + id));
        return vehiculoMapper.toDto(v);
    }

    private boolean puedeVer(Vehiculo vehiculo) {
        if (!permisos.esChofer()) {
            return true;
        }
        Integer ficha = permisos.fichaDelChofer();
        return ficha != null && choferRepository.findById(ficha)
                .map(c -> c.getVehiculo() != null && c.getVehiculo().getId().equals(vehiculo.getId()))
                .orElse(false);
    }

    @Override
    public VehiculoDto findByPatente(String patente) {
        if(vehiculoRepository.findByPatente(patente)==null){
            throw new ResourceNotFoundException("No existe el vehículo con la patente: " + patente);
        }
        Vehiculo v = vehiculoRepository.findByPatente(patente);
        return vehiculoMapper.toDto(v);
    }

    @Override
    public Boolean deleteById(Integer id) {
        if(vehiculoRepository.existsById(id)){
            VehiculoDto vehiculoDto = vehiculoMapper.toDto(vehiculoRepository.findById(id).get());
            vehiculoDto.setEstado(!vehiculoDto.getEstado());
            this.save(vehiculoDto);
            return true;
        }
        throw new ResourceNotFoundException("No existe el vehículo con el id: " + id);
    }

    @Override
    public Boolean deleteByPatente(String patente) {
        if(vehiculoRepository.existsVehiculoByPatente(patente)){
            VehiculoDto vehiculoDto = vehiculoMapper.toDto(vehiculoRepository.findByPatente(patente));
            vehiculoDto.setEstado(!vehiculoDto.getEstado());
            this.save(vehiculoDto);
            return true;
        }
        throw new ResourceNotFoundException("No existe el vehículo con la patente: " + patente);
    }

    @Override
    public Page<VehiculoDto> findPage(Pageable pageable) {
        return vehiculoRepository.findAllByOrderByIdAsc(pageable).map(vehiculoMapper::toDto);
    }

    @Override
    public List<VehiculoDto> findByTipoVehiculo(TiposVehiculo tiposVehiculo) {
        List<Vehiculo> list = this.vehiculoRepository.findByTipo(tiposVehiculo);
        List<VehiculoDto> listDto = new ArrayList<>();
        for (Vehiculo v : list) {
            listDto.add(vehiculoMapper.toDto(v));
        }
        return listDto;
    }

    @Override
    public Boolean save(VehiculoDto vehiculoDto) {
        verificador.vehiculoAEditar(vehiculoDto.getId());
        try{
            vehiculoRepository.save(vehiculoMapper.toEntity(vehiculoDto));
            return true;
        }
        catch(Exception e){
            System.err.println(e.getMessage());
            return false;
        }
    }
}
