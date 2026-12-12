package com.tripservice.tripservice.Service.Rendicion;

import com.tripservice.tripservice.Config.Permisos;
import com.tripservice.tripservice.Dto.MovimientoDto;
import com.tripservice.tripservice.Dto.RendicionNuevaDto;
import com.tripservice.tripservice.Dto.RendicionesxchoferDto;
import com.tripservice.tripservice.Dto.SaldoDto;
import com.tripservice.tripservice.Entity.Chofer;
import com.tripservice.tripservice.Entity.Rendicionesxchofer;
import com.tripservice.tripservice.Entity.Rendicionxviaje;
import com.tripservice.tripservice.Entity.RendicionxviajeId;
import com.tripservice.tripservice.Entity.Viaje;
import com.tripservice.tripservice.Exception.DatoInvalidoException;
import com.tripservice.tripservice.Exception.ResourceNotFoundException;
import com.tripservice.tripservice.Mapper.RendicionesxchoferMapper;
import com.tripservice.tripservice.Mapper.ResumenMapper;
import com.tripservice.tripservice.Repository.ChoferRepository;
import com.tripservice.tripservice.Repository.RendicionesxchoferRepository;
import com.tripservice.tripservice.Repository.RendicionxviajeRepository;
import com.tripservice.tripservice.Repository.UsuarioRepository;
import com.tripservice.tripservice.Repository.ViajeRepository;
import com.tripservice.tripservice.Service.Comun.VerificadorDeAgencia;
import com.tripservice.tripservice.Service.Rendicion.Movimientos.Movimiento;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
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

    RendicionService(RendicionesxchoferRepository rendicionesxchoferRepository,
                     RendicionesxchoferMapper rendicionesxchoferMapper, ResumenMapper resumenMapper,
                     ChoferRepository choferRepository, ViajeRepository viajeRepository,
                     RendicionxviajeRepository rendicionxviajeRepository, UsuarioRepository usuarioRepository,
                     VerificadorDeAgencia verificador, Permisos permisos) {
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
     * datos para calcular su movimiento. El total es la suma de esos movimientos; puede no
     * haber viajes (Q15). Si un viaje no cumple, no se guarda nada.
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
            nexo.setId(new RendicionxviajeId(viaje.getId(), idChofer));
            nexo.setViaje(viaje);
            nexo.setChofer(rendicion.getChofer());
            nexo.setIdrendicion(rendicion);
            nexo.setImporte(importe);
            rendicion.getRendicionxviajes().add(nexo);
        }
        rendicion.setTotalrendido(total);

        Rendicionesxchofer guardada = rendicionesxchoferRepository.save(rendicion);
        rendicionxviajeRepository.saveAll(guardada.getRendicionxviajes());
        log.info("Rendición {} del chofer {}: {} viajes, total {}", guardada.getId(), idChofer, ids.size(), total);
        return rendicionesxchoferMapper.toDto(guardada);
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
        if (rendicionxviajeRepository.existsById(new RendicionxviajeId(id, idChofer))) {
            throw new DatoInvalidoException("El viaje " + id + " ya está rendido para el chofer " + idChofer + ".");
        }
        Movimiento movimiento = Movimientos.calcular(viaje, idChofer);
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
        BigDecimal saldo = pendientes.stream()
                .map(MovimientoDto::importe)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new SaldoDto(resumenMapper.resumen(chofer), saldo, pendientes);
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
