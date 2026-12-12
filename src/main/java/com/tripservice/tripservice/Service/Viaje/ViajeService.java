package com.tripservice.tripservice.Service.Viaje;

import com.tripservice.tripservice.Config.Permisos;
import com.tripservice.tripservice.Repository.EmpresaRepository;
import com.tripservice.tripservice.Service.Comun.VerificadorDeAgencia;
import com.tripservice.tripservice.Dto.CambioDeViajeDto;
import com.tripservice.tripservice.Dto.ChoferResumenDto;
import com.tripservice.tripservice.Dto.TramoDto;
import com.tripservice.tripservice.Dto.ViajeDto;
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
import jakarta.persistence.EntityManager;
import lombok.extern.slf4j.Slf4j;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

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
    private final EntityManager entityManager;
    private final HistorialDeViajes historial;

    @Autowired
    ViajeService(ViajeRepository viajeRepository, ViajeMapper viajeMapper, ChoferRepository choferRepository, ClienteRepository clienteRepository, EmpresaRepository empresaRepository, VerificadorDeAgencia verificador, Permisos permisos, EntityManager entityManager, HistorialDeViajes historial) {
        this.entityManager = entityManager;
        this.historial = historial;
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
        return aDto(visible(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CambioDeViajeDto> cambios(Long id, Pageable pageable) {
        return historial.consultar(visible(id), pageable);
    }

    /** El chofer solo ve los viajes en que tiene un tramo; otro, como si no existiera (D34). */
    private Viaje visible(Long id) {
        return viajeRepository.findById(id)
                .filter(v -> !permisos.esChofer() || v.getTramos().stream()
                        .anyMatch(t -> t.getChofer() != null && permisos.esSuFicha(t.getChofer().getId())))
                .orElseThrow(() -> new ResourceNotFoundException("No existe el viaje con el id: " + id));
    }

    @Override
    public Page<ViajeDto> findByChofer(Integer idChofer, Pageable pageable) {
        // Validamos que el chofer exista antes de buscar sus viajes
        if (!choferRepository.existsById(idChofer)) {
            throw new ResourceNotFoundException("No existe el chofer con id: " + idChofer);
        }

        return viajeRepository.findByChofer(idChofer, pageable).map(this::aDto);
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
                .map(this::aDto)
                .toList();
    }

    @Override
    @Transactional
    public Boolean save(ViajeDto viajeDto) {
        guardar(viajeDto);
        return true;
    }

    @Override
    @Transactional
    public ViajeDto crear(ViajeDto viajeDto) {
        viajeDto.setId(null);
        return guardar(viajeDto);
    }

    @Override
    @Transactional
    public ViajeDto editar(Long id, ViajeDto viajeDto) {
        verificador.viajeAEditar(id);
        viajeDto.setId(id);
        return guardar(viajeDto);
    }

    /**
     * Crea el viaje, o lo edita si trae id. Al editar se respetan los cambios de estado
     * permitidos y lo rendido no se cambia (D39); sin estado, queda el que tenía.
     */
    private ViajeDto guardar(ViajeDto viajeDto) {
        verificarDatosMinimos(viajeDto);
        verificador.viajeAEditar(viajeDto.getId());
        Viaje guardado = viajeDto.getId() == null ? null : viajeRepository.findById(viajeDto.getId()).orElseThrow();
        ViajeDto antes = guardado == null ? null : viajeMapper.toDto(guardado);
        verificarTramos(viajeDto);
        viajeDto.getTramos().stream()
                .filter(t -> t.getChofer() != null)
                .forEach(t -> verificador.chofer(t.getChofer().id()));
        verificador.cliente(viajeDto.getCliente().id());
        if (viajeDto.getEmpresaPagadora() != null) {
            verificador.empresa(viajeDto.getEmpresaPagadora().id());
        }
        if (viajeDto.getClientePagador() != null) {
            verificador.cliente(viajeDto.getClientePagador().id());
        }
        if (viajeDto.getEstado() == null) {
            viajeDto.setEstado(antes == null ? Viaje.EstadoViaje.SIN_ASIGNAR : antes.getEstado());
        }
        verificarFacturaCobroYComision(viajeDto);
        repartirEntreTramos(viajeDto);
        if (viajeDto.getDomiciliosxviajes() != null) {
            viajeDto.getDomiciliosxviajes().stream()
                    .filter(d -> d.getDomicilio() != null)
                    .forEach(d -> verificador.domicilio(d.getDomicilio().getId()));
        }
        ReglasDeEdicion.verificarEstado(viajeDto);
        if (antes != null) {
            ReglasDeEdicion.verificarCambioDeEstado(antes.getEstado(), viajeDto.getEstado());
            ReglasDeEdicion.verificarLoRendido(antes, viajeDto, rindieron(guardado));
        }
        // Los errores de la base suben al manejador de errores (E1).
        Viaje nuevo = viajeRepository.saveAndFlush(viajeMapper.toEntity(viajeDto));
        // Se relee para devolver los nombres de las referencias y lo rendido.
        entityManager.refresh(nuevo);
        historial.registrar(nuevo, antes, viajeMapper.toDto(nuevo));
        return aDto(nuevo);
    }

    /** Los choferes que tienen una rendición vigente del viaje (D36). */
    private static Set<Integer> rindieron(Viaje viaje) {
        return viaje.getRendiciones().stream()
                .filter(r -> r.esVigente())
                .map(r -> r.getId().getChofer())
                .collect(Collectors.toSet());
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
        Set<Integer> choferes = choferesDeLosTramos(viaje);

        if (!viaje.getLlevaFactura() && (viaje.getNumeroFactura() != null || viaje.getFacturaHecha()
                || viaje.getEmisorFactura() != null || viaje.getChoferFactura() != null)) {
            throw new DatoInvalidoException("El viaje no lleva factura: sin número, emisor ni factura hecha.");
        }
        verificarParte(viaje.getEmisorFactura(), viaje.getChoferFactura(), choferes, "emite la factura");

        // Quién cobra se puede indicar antes del cobro; si no se indica, cobra el que factura (D35).
        if (!viaje.getCobrado() && viaje.getFechaCobro() != null) {
            throw new DatoInvalidoException("El viaje no está cobrado: sin fecha de cobro.");
        }
        if (viaje.getCobrado() && viaje.getCobrador() == null && viaje.getEmisorFactura() == null) {
            throw new DatoInvalidoException("Falta quién cobra el viaje: la agencia o un chofer.");
        }
        verificarParte(viaje.getCobrador(), viaje.getChoferCobro(), choferes, "cobra");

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

    /** La agencia no lleva chofer; un chofer tiene que tener algún tramo del viaje (D34). */
    private static void verificarParte(Viaje.Parte parte, ChoferResumenDto chofer, Set<Integer> choferes,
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
        if (idChofer != null && !choferes.contains(idChofer)) {
            throw new DatoInvalidoException("El chofer que " + accion + " tiene que tener un tramo del viaje.");
        }
    }

    /**
     * Tramos del viaje (D34): sin tramos queda uno sin chofer (alta rápida); si hay, van
     * numerados desde 1, sin saltos ni repetidos, y sus importes no son negativos.
     */
    private static void verificarTramos(ViajeDto viaje) {
        if (viaje.getTramos() == null || viaje.getTramos().isEmpty()) {
            viaje.setTramos(new ArrayList<>(List.of(new TramoDto().setOrden((short) 1))));
        }
        List<TramoDto> tramos = viaje.getTramos();
        if (tramos.stream().anyMatch(Objects::isNull)) {
            throw new DatoInvalidoException("Hay un tramo vacío.");
        }
        List<Short> ordenes = tramos.stream().map(TramoDto::getOrden).toList();
        for (short orden = 1; orden <= tramos.size(); orden++) {
            if (!ordenes.contains(orden)) {
                throw new DatoInvalidoException("Los tramos van numerados desde 1, sin saltos ni repetidos.");
            }
        }
        tramos.sort(Comparator.comparing(TramoDto::getOrden));
        for (TramoDto tramo : tramos) {
            if (tramo.getPagado() == null) tramo.setPagado(false);
            if (tramo.getChofer() != null && tramo.getChofer().id() == null) tramo.setChofer(null);
            // Un chofer sin alta en el sistema va por nombre, en vez de la ficha (D39).
            tramo.setChoferSinAlta(vacio(tramo.getChoferSinAlta()) ? null : tramo.getChoferSinAlta().strip());
            if (tramo.getChofer() != null && tramo.getChoferSinAlta() != null) {
                throw new DatoInvalidoException("El tramo " + tramo.getOrden()
                        + " lleva un chofer del sistema o el nombre de uno sin alta, no los dos.");
            }
            if (tramo.getChoferSinAlta() != null && tramo.getChoferSinAlta().length() > 100) {
                throw new DatoInvalidoException("El nombre del chofer sin alta va hasta 100 letras.");
            }
            if (tramo.getImporte() != null && tramo.getImporte().signum() < 0) {
                throw new DatoInvalidoException("El importe de un tramo no puede ser negativo.");
            }
            if (tramo.getComision() != null && tramo.getComision().signum() < 0) {
                throw new DatoInvalidoException("La comisión de un tramo no puede ser negativa.");
            }
        }
    }

    /**
     * Importe, comisión y "pagado" de los tramos (D34). Un solo tramo lleva todo el importe y
     * toda la comisión. Con varios, las partes, si están todas, suman el importe del viaje; la
     * comisión, si no se reparte a mano, la asume el tramo del chofer que factura.
     */
    private static void repartirEntreTramos(ViajeDto viaje) {
        List<TramoDto> tramos = viaje.getTramos();
        if (tramos.size() == 1) {
            tramos.getFirst().setImporte(viaje.getImporte()).setComision(viaje.getComision());
        } else {
            repartirImporte(viaje, tramos);
            repartirComision(viaje, tramos);
        }
        Integer cobro = choferQueCobra(viaje);
        for (TramoDto tramo : tramos) {
            Integer chofer = tramo.getChofer() == null ? null : tramo.getChofer().id();
            boolean tieneChofer = chofer != null || tramo.getChoferSinAlta() != null;
            if (tramo.getPagado() && (cobro == null || !tieneChofer || cobro.equals(chofer))) {
                throw new DatoInvalidoException(
                        "Un tramo se marca pagado solo si el viaje lo cobra otro chofer.");
            }
        }
    }

    private static void repartirImporte(ViajeDto viaje, List<TramoDto> tramos) {
        if (viaje.getImporte() == null || tramos.stream().anyMatch(t -> t.getImporte() == null)) return;
        BigDecimal suma = sumar(tramos.stream().map(TramoDto::getImporte).toList());
        if (suma.compareTo(viaje.getImporte()) != 0) {
            throw new DatoInvalidoException("Las partes de los tramos suman " + suma.toPlainString()
                    + " y el importe del viaje es " + viaje.getImporte().toPlainString() + ".");
        }
    }

    private static void repartirComision(ViajeDto viaje, List<TramoDto> tramos) {
        BigDecimal comision = viaje.getComision();
        boolean aMano = tramos.stream().anyMatch(t -> t.getComision() != null);
        if (aMano) {
            if (comision == null) {
                throw new DatoInvalidoException("Falta la comisión del viaje para repartirla entre los tramos.");
            }
            tramos.stream().filter(t -> t.getComision() == null).forEach(t -> t.setComision(BigDecimal.ZERO));
            BigDecimal suma = sumar(tramos.stream().map(TramoDto::getComision).toList());
            if (suma.compareTo(comision) != 0) {
                throw new DatoInvalidoException("Las comisiones de los tramos suman " + suma.toPlainString()
                        + " y la comisión del viaje es " + comision.toPlainString() + ".");
            }
            return;
        }
        // Sin reparto a mano, la asume el chofer que factura; si no factura un chofer, queda sin repartir.
        if (comision == null || viaje.getEmisorFactura() != Viaje.Parte.CHOFER) return;
        Integer factura = viaje.getChoferFactura().id();
        TramoDto delQueFactura = tramos.stream()
                .filter(t -> t.getChofer() != null && factura.equals(t.getChofer().id()))
                .findFirst().orElseThrow();
        tramos.forEach(t -> t.setComision(t == delQueFactura ? comision : BigDecimal.ZERO));
    }

    /** El chofer que cobra el viaje: el indicado o, si no hay, el que factura (D35); null si es la agencia. */
    static Integer choferQueCobra(ViajeDto viaje) {
        Viaje.Parte parte = viaje.getCobrador() != null ? viaje.getCobrador() : viaje.getEmisorFactura();
        ChoferResumenDto chofer = viaje.getCobrador() != null ? viaje.getChoferCobro() : viaje.getChoferFactura();
        return parte == Viaje.Parte.CHOFER && chofer != null ? chofer.id() : null;
    }

    private static BigDecimal sumar(List<BigDecimal> importes) {
        return importes.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static Set<Integer> choferesDeLosTramos(ViajeDto viaje) {
        return viaje.getTramos().stream()
                .filter(t -> t.getChofer() != null)
                .map(t -> t.getChofer().id())
                .collect(Collectors.toSet());
    }

    /**
     * El viaje para la respuesta. Al chofer no se le muestra el importe del viaje ni el
     * importe y la comisión de los tramos de otros; la comisión del viaje es la de sus tramos,
     * 0 si no le toca nada (D34). Si cobra la agencia, ve en sus tramos lo que le corresponde
     * y la comisión en 0, como en el cuaderno (D37).
     */
    private ViajeDto aDto(Viaje viaje) {
        ViajeDto dto = viajeMapper.toDto(viaje);
        if (!permisos.esChofer()) return dto;
        Integer ficha = permisos.fichaDelChofer();
        // Si cobra la agencia, el chofer ve lo que le corresponde, ya sin comisión (D37).
        Viaje.Parte cobra = viaje.getCobrador() != null ? viaje.getCobrador() : viaje.getEmisorFactura();
        boolean cobraLaAgencia = cobra == Viaje.Parte.AGENCIA;
        BigDecimal suya = BigDecimal.ZERO;
        for (TramoDto tramo : dto.getTramos()) {
            if (tramo.getChofer() != null && tramo.getChofer().id().equals(ficha)) {
                if (cobraLaAgencia) {
                    if (tramo.getImporte() != null && tramo.getComision() != null) {
                        tramo.setImporte(tramo.getImporte().subtract(tramo.getComision()));
                    }
                    tramo.setComision(BigDecimal.ZERO);
                } else if (tramo.getComision() != null) {
                    suya = suya.add(tramo.getComision());
                }
            } else {
                tramo.setImporte(null).setComision(null).setPagado(null).setRendido(null);
            }
        }
        dto.setImporte(null);
        dto.setComision(suya);
        // Para el chofer, rendido es que ya rindió su parte (D36).
        dto.setRendido(viaje.getRendiciones().stream()
                .anyMatch(r -> r.esVigente() && ficha.equals(r.getId().getChofer())));
        return dto;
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
