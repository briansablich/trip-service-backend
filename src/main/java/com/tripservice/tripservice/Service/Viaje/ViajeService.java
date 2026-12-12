package com.tripservice.tripservice.Service.Viaje;

import com.tripservice.tripservice.Config.Permisos;
import com.tripservice.tripservice.Repository.EmpresaRepository;
import com.tripservice.tripservice.Service.Comun.VerificadorDeAgencia;
import com.tripservice.tripservice.Dto.ChoferResumenDto;
import com.tripservice.tripservice.Dto.ViajeDto;
import com.tripservice.tripservice.Entity.Chofer;
import com.tripservice.tripservice.Entity.Cliente;
import com.tripservice.tripservice.Entity.Viaje;
import com.tripservice.tripservice.Mapper.ViajeMapper;
import com.tripservice.tripservice.Repository.ChoferRepository;
import com.tripservice.tripservice.Repository.ClienteRepository;
import com.tripservice.tripservice.Repository.ViajeRepository;
import com.tripservice.tripservice.Exception.DatoInvalidoException;
import com.tripservice.tripservice.Exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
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
        Page<Viaje> viajesPage = viajeRepository.findAllByOrderByFechaDescHoraBusquedaDescIdDesc(pageable);
        // En paginación, si la página está vacía no solemos lanzar excepción,
        // simplemente devolvemos la página vacía para que el front lo maneje.
        return viajesPage.map(viajeMapper::toDto);
    }

    @Override
    public Page<ViajeDto> findByEntreFechahoraviaje(LocalDate fecha1, LocalDate fecha2, Pageable pageable) {
        // Días de Argentina, ambos incluidos (D31; antes se cortaban en UTC, V13).
        return viajeRepository.findByFechaEntre(fecha1, fecha2, pageable)
                .map(viajeMapper::toDto);
    }

    @Override
    public Page<ViajeDto> findByFechahoraviajeEspecifica(LocalDate fecha1, Pageable pageable) {
        return viajeRepository.findByFechaEntre(fecha1, fecha1, pageable)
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
    @Transactional
    public Boolean save(ViajeDto viajeDto) {
        verificarDatosMinimos(viajeDto);
        verificador.viajeAEditar(viajeDto.getId());
        if (viajeDto.getChofer() != null) {
            verificador.chofer(viajeDto.getChofer().id());
        }
        verificador.cliente(viajeDto.getCliente().id());
        if (viajeDto.getEmpresaPagadora() != null) {
            verificador.empresa(viajeDto.getEmpresaPagadora().id());
        }
        if (viajeDto.getClientePagador() != null) {
            verificador.cliente(viajeDto.getClientePagador().id());
        }
        if (viajeDto.getEstado() == null) {
            viajeDto.setEstado(Viaje.EstadoViaje.SIN_ASIGNAR);
        }
        verificarFacturaCobroYComision(viajeDto);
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

    /**
     * Lo mínimo de un viaje, al crearlo y al editarlo (alta rápida, D32): pasajero, un solo
     * pagador, día, hora de búsqueda, y para el origen y el destino la zona o la dirección
     * (no hacen falta las dos). El resto se completa después.
     */
    private static void verificarDatosMinimos(ViajeDto viaje) {
        List<String> faltan = new ArrayList<>();
        if (viaje.getCliente() == null || viaje.getCliente().id() == null) faltan.add("cliente");
        if (viaje.getFecha() == null) faltan.add("fecha");
        if (viaje.getHoraBusqueda() == null) faltan.add("horaBusqueda");
        if (vacio(viaje.getZonaOrigen()) && ordenDeDireccion(viaje, true) == null) {
            faltan.add("zonaOrigen o dirección de origen");
        }
        if (vacio(viaje.getZonaDestino()) && ordenDeDireccion(viaje, false) == null) {
            faltan.add("zonaDestino o dirección de destino");
        }
        boolean pagaEmpresa = viaje.getEmpresaPagadora() != null && viaje.getEmpresaPagadora().id() != null;
        boolean pagaCliente = viaje.getClientePagador() != null && viaje.getClientePagador().id() != null;
        if (!pagaEmpresa && !pagaCliente) faltan.add("empresaPagadora o clientePagador");
        if (!faltan.isEmpty()) {
            throw new DatoInvalidoException("Faltan datos del viaje: " + String.join(", ", faltan) + ".");
        }
        if (pagaEmpresa && pagaCliente) {
            throw new DatoInvalidoException("El viaje lo paga una empresa o un cliente, no los dos.");
        }
        if (viaje.getDomiciliosxviajes() != null) {
            List<Short> ordenes = viaje.getDomiciliosxviajes().stream()
                    .map(d -> d.getId() == null ? null : d.getId().getOrden())
                    .toList();
            if (ordenes.stream().anyMatch(o -> o == null || o < 1)) {
                throw new DatoInvalidoException("Cada dirección del viaje lleva su orden: 1 es el origen.");
            }
            if (ordenes.stream().distinct().count() < ordenes.size()) {
                throw new DatoInvalidoException("Dos direcciones del viaje tienen el mismo orden.");
            }
            if (viaje.getDomiciliosxviajes().stream()
                    .anyMatch(d -> d.getDomicilio() == null || d.getDomicilio().getId() == null)) {
                throw new DatoInvalidoException("Cada dirección del viaje indica su domicilio.");
            }
        }
    }

    /**
     * Factura, cobro y comisión (D33). Jackson arma el DTO por constructor, así que los
     * valores por defecto de los campos no se aplican: los que faltan valen {@code false}.
     */
    private static void verificarFacturaCobroYComision(ViajeDto viaje) {
        if (viaje.getLlevaFactura() == null) viaje.setLlevaFactura(false);
        if (viaje.getFacturaHecha() == null) viaje.setFacturaHecha(false);
        if (viaje.getCobrado() == null) viaje.setCobrado(false);
        if (vacio(viaje.getNumeroFactura())) viaje.setNumeroFactura(null);
        Integer idChofer = viaje.getChofer() == null ? null : viaje.getChofer().id();

        if (!viaje.getLlevaFactura() && (viaje.getNumeroFactura() != null || viaje.getFacturaHecha()
                || viaje.getEmisorFactura() != null || viaje.getChoferFactura() != null)) {
            throw new DatoInvalidoException("El viaje no lleva factura: sin número, emisor ni factura hecha.");
        }
        verificarParte(viaje.getEmisorFactura(), viaje.getChoferFactura(), idChofer, "emite la factura");

        if (!viaje.getCobrado() && (viaje.getFechaCobro() != null || viaje.getCobrador() != null
                || viaje.getChoferCobro() != null)) {
            throw new DatoInvalidoException("El viaje no está cobrado: sin fecha de cobro ni quién cobró.");
        }
        if (viaje.getCobrado() && viaje.getCobrador() == null) {
            throw new DatoInvalidoException("Falta quién cobró el viaje: la agencia o un chofer.");
        }
        verificarParte(viaje.getCobrador(), viaje.getChoferCobro(), idChofer, "cobró");

        if (viaje.getEmisorFactura() == Viaje.Parte.AGENCIA && viaje.getCobrador() == Viaje.Parte.CHOFER) {
            throw new DatoInvalidoException("Si factura la agencia, no puede cobrar el chofer.");
        }

        BigDecimal importe = viaje.getImporte();
        BigDecimal comision = viaje.getComision();
        if (importe != null && importe.signum() < 0) {
            throw new DatoInvalidoException("El importe no puede ser negativo.");
        }
        if (comision != null && comision.signum() < 0) {
            throw new DatoInvalidoException("La comisión no puede ser negativa.");
        }
        if (comision != null && importe != null && comision.compareTo(importe) > 0) {
            throw new DatoInvalidoException("La comisión no puede ser mayor que el importe del viaje.");
        }
    }

    /**
     * La agencia no lleva chofer; un chofer tiene que ser el del viaje (hasta que haya tramos,
     * Fase 3, paso 3c).
     */
    private static void verificarParte(Viaje.Parte parte, ChoferResumenDto chofer, Integer idChoferDelViaje,
                                       String accion) {
        Integer idChofer = chofer == null ? null : chofer.id();
        if (parte == Viaje.Parte.AGENCIA && idChofer != null) {
            throw new DatoInvalidoException("Si la agencia " + accion + ", no se indica chofer.");
        }
        if (parte == Viaje.Parte.CHOFER && idChofer == null) {
            throw new DatoInvalidoException("Falta el chofer que " + accion + ".");
        }
        if (parte == null && idChofer != null) {
            throw new DatoInvalidoException("Falta indicar quién " + accion + ": la agencia o un chofer.");
        }
        if (idChofer != null && !idChofer.equals(idChoferDelViaje)) {
            throw new DatoInvalidoException("El chofer que " + accion + " tiene que ser el del viaje.");
        }
    }

    /**
     * Orden de la dirección de origen ({@code origen}) o de destino entre los domicilios del
     * viaje, o {@code null} si no hay (D32): la de orden 1 es el origen, la de orden más alto
     * es el destino y las del medio son paradas. Un viaje con una sola dirección no tiene
     * dirección de destino.
     */
    private static Short ordenDeDireccion(ViajeDto viaje, boolean origen) {
        if (viaje.getDomiciliosxviajes() == null) return null;
        List<Short> ordenes = viaje.getDomiciliosxviajes().stream()
                .filter(d -> d.getDomicilio() != null && d.getDomicilio().getId() != null)
                .filter(d -> d.getId() != null && d.getId().getOrden() != null)
                .map(d -> d.getId().getOrden())
                .sorted()
                .toList();
        if (origen) return ordenes.contains((short) 1) ? (short) 1 : null;
        Short ultimo = ordenes.isEmpty() ? null : ordenes.getLast();
        return ultimo != null && ultimo > 1 ? ultimo : null;
    }

    private static boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }

}
