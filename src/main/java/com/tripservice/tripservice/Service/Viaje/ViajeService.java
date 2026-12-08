package com.tripservice.tripservice.Service.Viaje;

import com.tripservice.tripservice.Config.Permisos;
import com.tripservice.tripservice.Repository.EmpresaRepository;
import com.tripservice.tripservice.Service.Comun.VerificadorDeAgencia;
import com.tripservice.tripservice.Dto.ViajeDto;
import com.tripservice.tripservice.Entity.Chofer;
import com.tripservice.tripservice.Entity.Cliente;
import com.tripservice.tripservice.Entity.Viaje;
import com.tripservice.tripservice.Mapper.ViajeMapper;
import com.tripservice.tripservice.Repository.ChoferRepository;
import com.tripservice.tripservice.Repository.ClienteRepository;
import com.tripservice.tripservice.Repository.ViajeRepository;
import com.tripservice.tripservice.Exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;


import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;

@Slf4j
@Service
class ViajeService implements IViajeService {

    private final Permisos permisos;

    private final VerificadorDeAgencia verificador;

    private final ViajeRepository viajeRepository;
    private final ViajeMapper viajeMapper;
    private final ChoferRepository choferRepository;
    private final ClienteRepository clienteRepository;
    private final EmpresaRepository empresaRepository;

    @Autowired
    ViajeService(ViajeRepository viajeRepository, ViajeMapper viajeMapper, ChoferRepository choferRepository, ClienteRepository clienteRepository, EmpresaRepository empresaRepository, VerificadorDeAgencia verificador, Permisos permisos) {
        this.permisos = permisos;
        this.empresaRepository = empresaRepository;
        this.verificador = verificador;
        this.viajeRepository = viajeRepository;
        this.viajeMapper = viajeMapper;
        this.choferRepository = choferRepository;
        this.clienteRepository = clienteRepository;
    }

    @Override
    public ViajeDto findById(Long id) {
        // El chofer solo ve sus viajes; uno de otro chofer, como si no existiera.
        return viajeRepository.findById(id)
                .filter(v -> permisos.puedeVerDatoDelChofer(v.getChofer() == null ? null : v.getChofer().getId()))
                .map(viajeMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el viaje con el id: " + id));
    }

    @Override
    public Page<ViajeDto> findByChofer(Integer idChofer, Pageable pageable) {
        // Validamos que el chofer exista antes de buscar sus viajes
        if (!choferRepository.existsById(idChofer)) {
            throw new ResourceNotFoundException("No existe el chofer con id: " + idChofer);
        }

        // Aquí podrías usar el id directamente si tu repo lo permite,
        // o buscar la entidad si el repo pide el objeto Chofer.
        Chofer chofer = choferRepository.getReferenceById(idChofer);
        return viajeRepository.findByChofer(chofer, pageable).map(viajeMapper::toDto);
    }

    @Override
    public Page<ViajeDto> findPageOrderByFechahoraviaje(Pageable pageable) {
        Page<Viaje> viajesPage = viajeRepository.findAllByOrderByFechahoraviajeDescIdDesc(pageable);
        // En paginación, si la página está vacía no solemos lanzar excepción,
        // simplemente devolvemos la página vacía para que el front lo maneje.
        return viajesPage.map(viajeMapper::toDto);
    }

    @Override
    public Page<ViajeDto> findByEntreFechahoraviaje(LocalDate fecha1, LocalDate fecha2, Pageable pageable) {
        Instant inicio = fecha1.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant fin = fecha2.atTime(LocalTime.MAX).atZone(ZoneOffset.UTC).toInstant(); // Fin del día 2

        return viajeRepository.findByFechahoraviajeBetween(inicio, fin, pageable)
                .map(viajeMapper::toDto);
    }

    @Override
    public Page<ViajeDto> findByFechahoraviajeEspecifica(LocalDate fecha1, Pageable pageable) {
        Instant inicio = fecha1.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant fin = fecha1.atTime(LocalTime.MAX).atZone(ZoneOffset.UTC).toInstant();

        return viajeRepository.findByFechahoraviajeBetween(inicio, fin, pageable)
                .map(viajeMapper::toDto);
    }

    @Override
    public Page<ViajeDto> findByEmpresa(Integer idEmpresa, Pageable pageable) {
        if (!empresaRepository.existsById(idEmpresa)) {
            throw new ResourceNotFoundException("No existe la empresa con id: " + idEmpresa);
        }
        // Validar empresa si es necesario
        return viajeRepository.findByEmpresa(idEmpresa, pageable).map(viajeMapper::toDto);
    }

    @Override
    public Page<ViajeDto> findAllByCliente(Integer idCliente, Pageable pageable) {
        if (!clienteRepository.existsById(idCliente)) {
            throw new ResourceNotFoundException("No existe el cliente con id: " + idCliente);
        }
        Cliente cliente = clienteRepository.getReferenceById(idCliente);
        return viajeRepository.findAllByCliente(cliente, pageable).map(viajeMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ViajeDto> findViajesRendidos(Integer idChofer, boolean incluir) {
        if (!choferRepository.existsById(idChofer)) {
            throw new ResourceNotFoundException("No existe el chofer con id: " + idChofer);
        }
        List<Viaje> viajes = incluir
                ? viajeRepository.findRendidosByChofer(idChofer)
                : viajeRepository.findSinRendirByChofer(idChofer);
        return viajes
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
    @Transactional
    public Boolean save(ViajeDto viajeDto) {
        verificador.viajeAEditar(viajeDto.getId());
        if (viajeDto.getChofer() != null) {
            verificador.chofer(viajeDto.getChofer().getId());
        }
        if (viajeDto.getCliente() != null) {
            verificador.cliente(viajeDto.getCliente().getId());
        }
        if (viajeDto.getDomiciliosxviajes() != null) {
            viajeDto.getDomiciliosxviajes().stream()
                    .filter(d -> d.getDomicilio() != null)
                    .forEach(d -> verificador.domicilio(d.getDomicilio().getId()));
        }
        // Es mejor dejar que las excepciones de BD (como FK violada)
        // suban para que el GlobalExceptionHandler las capture.
        try {
            viajeRepository.save(viajeMapper.toEntity(viajeDto));
            return true;
        } catch (Exception e) {
            // Loguear el error es buena práctica
            log.error("Error al guardar viaje: {}", e.getMessage());
            return false;
        }
    }

    @Override
    @Transactional
    public Boolean deleteById(Long id) {
        if (viajeRepository.existsById(id)) {
            viajeRepository.deleteById(id);
            return true;
        } else {
            throw new ResourceNotFoundException("No se puede eliminar: No existe el viaje con id: " + id);
        }
    }

}
