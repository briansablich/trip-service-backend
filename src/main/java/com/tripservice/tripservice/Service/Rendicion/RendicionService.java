package com.tripservice.tripservice.Service.Rendicion;

import com.tripservice.tripservice.Config.Horario;
import com.tripservice.tripservice.Config.Permisos;
import com.tripservice.tripservice.Dto.CambioDeEstadoDeRendicionDto;
import com.tripservice.tripservice.Dto.MovimientoDto;
import com.tripservice.tripservice.Dto.MovimientoManualDto;
import com.tripservice.tripservice.Dto.MovimientoNuevoDto;
import com.tripservice.tripservice.Dto.RendicionNuevaDto;
import com.tripservice.tripservice.Dto.RendicionesxchoferDto;
import com.tripservice.tripservice.Dto.SaldoDto;
import com.tripservice.tripservice.Entity.Chofer;
import com.tripservice.tripservice.Entity.Movimiento;
import com.tripservice.tripservice.Entity.Rendicionesxchofer;
import com.tripservice.tripservice.Entity.Rendicionxviaje;
import com.tripservice.tripservice.Entity.RendicionxviajeId;
import com.tripservice.tripservice.Entity.Viaje;
import com.tripservice.tripservice.Exception.DatoInvalidoException;
import com.tripservice.tripservice.Exception.ResourceNotFoundException;
import com.tripservice.tripservice.Mapper.RendicionesxchoferMapper;
import com.tripservice.tripservice.Mapper.ResumenMapper;
import com.tripservice.tripservice.Repository.ChoferRepository;
import com.tripservice.tripservice.Repository.MovimientoRepository;
import com.tripservice.tripservice.Repository.RendicionesxchoferRepository;
import com.tripservice.tripservice.Repository.RendicionxviajeRepository;
import com.tripservice.tripservice.Repository.UsuarioRepository;
import com.tripservice.tripservice.Repository.ViajeRepository;
import com.tripservice.tripservice.Service.Comun.VerificadorDeAgencia;
import com.tripservice.tripservice.Service.Rendicion.Movimientos.MovimientoDeViaje;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Slf4j
@Service
class RendicionService implements IRendicionService {

    private final Permisos permisos;
    private final VerificadorDeAgencia verificador;
    private final RendicionesxchoferRepository rendicionesxchoferRepository;
    private final RendicionesxchoferMapper rendicionesxchoferMapper;
    private final ResumenMapper resumenMapper;
    private final ChoferRepository choferRepository;
    private final ViajeRepository viajeRepository;
    private final RendicionxviajeRepository rendicionxviajeRepository;
    private final UsuarioRepository usuarioRepository;
    private final MovimientoRepository movimientoRepository;

    RendicionService(RendicionesxchoferRepository rendicionesxchoferRepository,
                     RendicionesxchoferMapper rendicionesxchoferMapper, ResumenMapper resumenMapper,
                     ChoferRepository choferRepository, ViajeRepository viajeRepository,
                     RendicionxviajeRepository rendicionxviajeRepository, UsuarioRepository usuarioRepository,
                     MovimientoRepository movimientoRepository, VerificadorDeAgencia verificador, Permisos permisos) {
        this.movimientoRepository = movimientoRepository;
        this.permisos = permisos;
        this.verificador = verificador;
        this.rendicionesxchoferRepository = rendicionesxchoferRepository;
        this.rendicionesxchoferMapper = rendicionesxchoferMapper;
        this.resumenMapper = resumenMapper;
        this.choferRepository = choferRepository;
        this.viajeRepository = viajeRepository;
        this.rendicionxviajeRepository = rendicionxviajeRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Rinde los viajes elegidos de un chofer (D36). Cada viaje tiene que tener un tramo del
     * chofer, estar FINALIZADO o CANCELADO_CON_COSTO, no estar rendido para él y tener los
     * datos para calcular su movimiento. Se le suman los movimientos manuales elegidos (D38).
     * Puede no haber viajes (Q15). Si algo no cumple, no se guarda nada.
     */
    @Override
    @Transactional
    public RendicionesxchoferDto crear(RendicionNuevaDto pedido) {
        if (pedido.chofer() == null || pedido.chofer().id() == null) {
            throw new DatoInvalidoException("Falta el chofer de la rendición.");
        }
        Integer idChofer = pedido.chofer().id();
        verificador.chofer(idChofer);
        List<Long> ids = pedido.viajes() == null ? List.of() : pedido.viajes();
        Set<Long> vistos = new HashSet<>();
        for (Long id : ids) {
            if (id == null) throw new DatoInvalidoException("Hay un viaje vacío en la rendición.");
            if (!vistos.add(id)) {
                throw new DatoInvalidoException("El viaje " + id + " está repetido en la rendición.");
            }
            verificador.viaje(id);
        }

        List<Movimiento> movimientos = movimientosARendir(pedido.movimientos(), idChofer);

        Rendicionesxchofer rendicion = new Rendicionesxchofer();
        rendicion.setChofer(choferRepository.getReferenceById(idChofer));
        rendicion.setFormaDePago(pedido.formaDePago());
        rendicion.setObservaciones(pedido.observaciones());
        rendicion.setAutor(usuarioRepository.getReferenceById(permisos.idUsuario()));
        BigDecimal total = BigDecimal.ZERO;
        for (Long id : ids) {
            Viaje viaje = viajeRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("No existe el viaje con el id: " + id));
            BigDecimal importe = importeARendir(viaje, idChofer);
            total = total.add(importe);
            Rendicionxviaje nexo = new Rendicionxviaje();
            nexo.setViaje(viaje);
            nexo.setChofer(rendicion.getChofer());
            nexo.setIdrendicion(rendicion);
            nexo.setImporte(importe);
            rendicion.getRendicionxviajes().add(nexo);
        }
        for (Movimiento movimiento : movimientos) {
            total = total.add(movimiento.getImporte());
        }
        rendicion.setTotalrendido(total);

        Rendicionesxchofer guardada = rendicionesxchoferRepository.save(rendicion);
        for (Rendicionxviaje nexo : guardada.getRendicionxviajes()) {
            nexo.setId(new RendicionxviajeId(nexo.getViaje().getId(), idChofer, guardada.getId()));
        }
        rendicionxviajeRepository.saveAll(guardada.getRendicionxviajes());
        for (Movimiento movimiento : movimientos) {
            movimiento.setRendicion(guardada);
            guardada.getMovimientos().add(movimiento);
        }
        log.info("Rendición {} del chofer {}: {} viajes, {} movimientos, total {}", guardada.getId(), idChofer,
                ids.size(), movimientos.size(), total);
        return rendicionesxchoferMapper.toDto(guardada);
    }

    /** Los movimientos manuales a rendir: del chofer, de la agencia y pendientes (D38). */
    private List<Movimiento> movimientosARendir(List<Long> ids, Integer idChofer) {
        if (ids == null) return List.of();
        Set<Long> vistos = new HashSet<>();
        List<Movimiento> movimientos = new java.util.ArrayList<>();
        for (Long id : ids) {
            if (id == null) throw new DatoInvalidoException("Hay un movimiento vacío en la rendición.");
            if (!vistos.add(id)) {
                throw new DatoInvalidoException("El movimiento " + id + " está repetido en la rendición.");
            }
            Movimiento movimiento = movimientoRepository.findById(id)
                    .orElseThrow(() -> new DatoInvalidoException("No existe el movimiento " + id + " en esta agencia."));
            if (!idChofer.equals(movimiento.getChofer().getId())) {
                throw new DatoInvalidoException("El movimiento " + id + " es de otro chofer.");
            }
            if (!movimiento.pendiente()) {
                throw new DatoInvalidoException("El movimiento " + id + " ya está rendido.");
            }
            movimientos.add(movimiento);
        }
        return movimientos;
    }

    /**
     * Anula una rendición (D38, Q14): no se edita ni se borra; queda ANULADA con fecha, autor
     * y motivo, y sus viajes y movimientos vuelven a quedar pendientes.
     */
    @Override
    @Transactional
    public RendicionesxchoferDto cambiarEstado(Long id, CambioDeEstadoDeRendicionDto cambio) {
        Rendicionesxchofer rendicion = rendicionesxchoferRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la rendicion con el id: " + id));
        if (cambio.estado() != Rendicionesxchofer.Estado.ANULADA) {
            throw new DatoInvalidoException("Una rendición solo se puede anular: estado ANULADA.");
        }
        if (rendicion.getEstado() == Rendicionesxchofer.Estado.ANULADA) {
            throw new DatoInvalidoException("La rendición " + id + " ya está anulada.");
        }
        if (cambio.motivo() == null || cambio.motivo().isBlank()) {
            throw new DatoInvalidoException("Falta el motivo de la anulación.");
        }
        rendicion.setEstado(Rendicionesxchofer.Estado.ANULADA);
        rendicion.setFechaAnulacion(LocalDateTime.now(Horario.ZONA));
        rendicion.setAutorAnulacion(usuarioRepository.getReferenceById(permisos.idUsuario()));
        rendicion.setMotivoAnulacion(cambio.motivo().trim());
        // NULL libera el viaje para otra rendición sin perder esta fila (V11).
        rendicion.getRendicionxviajes().forEach(nexo -> nexo.setVigente(null));
        log.info("Rendición {} anulada", id);
        return rendicionesxchoferMapper.toDto(rendicion);
    }

    /** Carga un movimiento manual en el saldo del chofer (D38). */
    @Override
    @Transactional
    public MovimientoManualDto crearMovimiento(Integer idChofer, MovimientoNuevoDto pedido) {
        Chofer chofer = choferRepository.findById(idChofer)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el chofer con id: " + idChofer));
        if (pedido.tipo() == null) throw new DatoInvalidoException("Falta el tipo de movimiento.");
        if (pedido.importe() == null) throw new DatoInvalidoException("Falta el importe del movimiento.");
        if (pedido.importe().signum() == 0) {
            throw new DatoInvalidoException("El importe del movimiento no puede ser 0.");
        }
        if (pedido.motivo() == null || pedido.motivo().isBlank()) {
            throw new DatoInvalidoException("Falta el motivo del movimiento.");
        }
        Movimiento movimiento = new Movimiento();
        if (pedido.viaje() != null) {
            verificador.viaje(pedido.viaje());
            Viaje viaje = viajeRepository.findById(pedido.viaje()).orElseThrow();
            if (viaje.getTramos().stream().noneMatch(t -> t.getChofer() != null
                    && idChofer.equals(t.getChofer().getId()))) {
                throw new DatoInvalidoException("El viaje " + viaje.getId() + " no tiene tramos del chofer " + idChofer + ".");
            }
            movimiento.setViaje(viaje);
        }
        movimiento.setChofer(chofer);
        movimiento.setTipo(pedido.tipo());
        movimiento.setFecha(pedido.fecha() != null ? pedido.fecha() : LocalDate.now(Horario.ZONA));
        movimiento.setImporte(pedido.importe());
        movimiento.setMotivo(pedido.motivo().trim());
        movimiento.setAutor(usuarioRepository.getReferenceById(permisos.idUsuario()));
        Movimiento guardado = movimientoRepository.save(movimiento);
        log.info("Movimiento {} del chofer {}: {} {}", guardado.getId(), idChofer, guardado.getTipo(), guardado.getImporte());
        return aDto(guardado);
    }

    private MovimientoManualDto aDto(Movimiento movimiento) {
        return new MovimientoManualDto(movimiento.getId(), movimiento.getTipo(), movimiento.getFecha(),
                movimiento.getImporte(), movimiento.getMotivo(),
                movimiento.getViaje() == null ? null : movimiento.getViaje().getId(),
                rendicionesxchoferMapper.autor(movimiento.getAutor()));
    }

    private BigDecimal importeARendir(Viaje viaje, Integer idChofer) {
        Long id = viaje.getId();
        if (viaje.getTramos().stream().noneMatch(t -> t.getChofer() != null
                && idChofer.equals(t.getChofer().getId()))) {
            throw new DatoInvalidoException("El viaje " + id + " no tiene tramos del chofer " + idChofer + ".");
        }
        if (!Movimientos.ESTADOS_QUE_CUENTAN.contains(viaje.getEstado())) {
            throw new DatoInvalidoException("El viaje " + id + " no se puede rendir: está " + viaje.getEstado() + ".");
        }
        if (rendicionxviajeRepository.existsByViajeIdAndChoferIdAndVigenteTrue(id, idChofer)) {
            throw new DatoInvalidoException("El viaje " + id + " ya está rendido para el chofer " + idChofer + ".");
        }
        MovimientoDeViaje movimiento = Movimientos.calcular(viaje, idChofer);
        if (movimiento.falta() != null) {
            throw new DatoInvalidoException("El viaje " + id + " no se puede rendir: falta " + movimiento.falta() + ".");
        }
        return movimiento.importe();
    }

    @Override
    @Transactional(readOnly = true)
    public SaldoDto saldo(Integer idChofer) {
        Chofer chofer = choferRepository.findById(idChofer)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el chofer con id: " + idChofer));
        List<MovimientoDto> pendientes = viajeRepository
                .findPendientesDeRendir(idChofer, Movimientos.ESTADOS_QUE_CUENTAN).stream()
                .map(viaje -> Movimientos.aDto(viaje, Movimientos.calcular(viaje, idChofer)))
                .toList();
        List<MovimientoManualDto> movimientos = movimientoRepository.findPendientes(idChofer).stream()
                .map(this::aDto)
                .toList();
        BigDecimal saldo = pendientes.stream()
                .map(MovimientoDto::importe)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        saldo = movimientos.stream().map(MovimientoManualDto::importe).reduce(saldo, BigDecimal::add);
        return new SaldoDto(resumenMapper.resumen(chofer), saldo, pendientes, movimientos);
    }

    @Override
    @Transactional(readOnly = true)
    public RendicionesxchoferDto findById(Long id) {
        // El chofer solo ve sus rendiciones; una de otro chofer, como si no existiera.
        return rendicionesxchoferRepository.findById(id)
                .filter(r -> permisos.puedeVerDatoDelChofer(r.getChofer().getId()))
                .map(rendicionesxchoferMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la rendicion con el id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RendicionesxchoferDto> findPage(Pageable pageable) {
        return rendicionesxchoferRepository.findAllByOrderByFechaHoraActualizacionDescIdDesc(pageable)
                .map(rendicionesxchoferMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RendicionesxchoferDto> findByChoferId(Integer idChofer, Pageable pageable) {
        if (!choferRepository.existsById(idChofer)) {
            throw new ResourceNotFoundException("No existe el chofer con id: " + idChofer);
        }
        Chofer chofer = choferRepository.getReferenceById(idChofer);
        return rendicionesxchoferRepository.findByChoferOrderByFechaHoraActualizacionDescIdDesc(chofer, pageable)
                .map(rendicionesxchoferMapper::toDto);
    }
}
