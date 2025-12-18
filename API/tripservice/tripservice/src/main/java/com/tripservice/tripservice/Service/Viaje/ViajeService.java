package com.tripservice.tripservice.Service.Viaje;

import com.tripservice.tripservice.Dto.ViajeDto;
import com.tripservice.tripservice.Entity.Chofer;
import com.tripservice.tripservice.Entity.Cliente;
import com.tripservice.tripservice.Entity.Viaje;
import com.tripservice.tripservice.Mapper.ViajeMapper;
import com.tripservice.tripservice.Repository.ChoferRepository;
import com.tripservice.tripservice.Repository.ClienteRepository;
import com.tripservice.tripservice.Repository.ViajeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

@Service
class ViajeService implements IViajeService {

    private final ViajeRepository viajeRepository;
    private final ViajeMapper viajeMapper;
    private final ChoferRepository choferRepository;
    private final ClienteRepository clienteRepository;

    @Autowired
    ViajeService(ViajeRepository viajeRepository, ViajeMapper viajeMapper, ChoferRepository choferRepository, ClienteRepository clienteRepository) {
        this.viajeRepository = viajeRepository;
        this.viajeMapper = viajeMapper;
        this.choferRepository = choferRepository;
        this.clienteRepository = clienteRepository;
    }

    @Override
    public ViajeDto findById(Long id) {
        Viaje viaje = viajeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el viaje con el id: " + id));
        return viajeMapper.toDto(viaje);
    }

    @Override
    public Page<ViajeDto> findByChofer(Integer idChofer, Pageable pageable) {
        Chofer chofer = choferRepository.findById(idChofer)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el chofer"));
        Page<Viaje> viajesPage = viajeRepository.findByChofer(chofer, pageable);
        return viajesPage.map(viajeMapper::toDto);
    }

    @Override
    public Page<ViajeDto> findPageOrderByFechahoraviaje(Pageable pageable) {
        Page<Viaje> viajesPage = viajeRepository.findAllByOrderByFechahoraviajeDesc(pageable);
        return viajesPage.map(viajeMapper::toDto);
    }

    @Override
    public Page<ViajeDto> findByFechahoraviaje(LocalDate fecha1, LocalDate fecha2, Pageable pageable) {
        Instant inicio = fecha1.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant fin = fecha2.atStartOfDay(ZoneOffset.UTC).toInstant();
        Page<Viaje> viajesPage = viajeRepository.findByFechahoraviajeBetween(inicio, fin, pageable);
        return viajesPage.map(viajeMapper::toDto);
    }

//    @Override
//    public Page<ViajeDto> findByFechahoraviaje(LocalDate fecha1, LocalDate fecha2, Pageable pageable) {
//        Instant inicio = fecha.atStartOfDay(ZoneOffset.UTC).toInstant();
//        Instant fin = fecha.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
//        Page<Viaje> viajesPage = viajeRepository.findByFechahoraviajeBetween(inicio, fin, pageable);
//        return viajesPage.map(viajeMapper::toDto);
//    }

    @Override
    public Page<ViajeDto> findByEmpresa(Integer idEmpresa, Pageable pageable) {
        Page<Viaje> viajesPage = viajeRepository.findByEmpresa(idEmpresa, pageable);
        return viajesPage.map(viajeMapper::toDto);
    }

    @Override
    public Page<ViajeDto> findAllByCliente(Integer idCliente, Pageable pageable) {
        Cliente cliente = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el cliente"));
        Page<Viaje> viajesPage = viajeRepository.findAllByCliente(cliente, pageable);
        return viajesPage.map(viajeMapper::toDto);
    }

    @Override
    @Transactional
    public List<ViajeDto> findViajesRendidos(Integer idChofer, boolean incluir) {
        return viajeRepository.getViajesRendidos(idChofer,incluir)
                .stream()
                .map(viajeMapper::toDto)
                .toList();
    }

    @Override
    public List<ViajeDto> findAll() {
        return viajeRepository.findAll()
                .stream()
                .map(viajeMapper::toDto)
                .toList();
    }

    @Override
    public boolean save(ViajeDto viajeDto) {
        try {
            viajeRepository.save(viajeMapper.toEntity(viajeDto));
            return true;
        } catch (Exception e) {
            System.err.println(e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteById(Long id) {
        if(viajeRepository.existsById(id)){
            viajeRepository.deleteById(id);
            return true;
        } else return false;
    }

}
