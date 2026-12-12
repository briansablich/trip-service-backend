package com.tripservice.tripservice.Service.Viaje;

import com.tripservice.tripservice.Dto.ChoferResumenDto;
import com.tripservice.tripservice.Dto.TramoDto;
import com.tripservice.tripservice.Dto.ViajeDto;
import com.tripservice.tripservice.Entity.Viaje;
import com.tripservice.tripservice.Entity.Viaje.EstadoViaje;
import com.tripservice.tripservice.Exception.DatoInvalidoException;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import static com.tripservice.tripservice.Entity.Viaje.EstadoViaje.ASIGNADO;
import static com.tripservice.tripservice.Entity.Viaje.EstadoViaje.CANCELADO;
import static com.tripservice.tripservice.Entity.Viaje.EstadoViaje.CANCELADO_CON_COSTO;
import static com.tripservice.tripservice.Entity.Viaje.EstadoViaje.FINALIZADO;
import static com.tripservice.tripservice.Entity.Viaje.EstadoViaje.SIN_ASIGNAR;

/**
 * Qué se puede cambiar de un viaje (D39): los cambios de estado permitidos y el bloqueo de
 * lo rendido. Compara el viaje guardado con el pedido, los dos ya normalizados como DTO.
 */
final class ReglasDeEdicion {

    /** Los cambios de estado permitidos; quedarse en el mismo estado siempre se puede. */
    private static final Map<EstadoViaje, Set<EstadoViaje>> PASA_A = Map.of(
            SIN_ASIGNAR, EnumSet.of(ASIGNADO, CANCELADO),
            ASIGNADO, EnumSet.of(SIN_ASIGNAR, FINALIZADO, CANCELADO, CANCELADO_CON_COSTO),
            FINALIZADO, EnumSet.of(ASIGNADO, CANCELADO_CON_COSTO),
            CANCELADO_CON_COSTO, EnumSet.of(FINALIZADO, CANCELADO),
            CANCELADO, EnumSet.of(SIN_ASIGNAR));

    /** Los estados que entran en una rendición: un viaje con tramos rendidos no sale de ellos. */
    private static final Set<EstadoViaje> RENDIBLES = EnumSet.of(FINALIZADO, CANCELADO_CON_COSTO);

    private ReglasDeEdicion() {
    }

    /** Un viaje ASIGNADO tiene chofer en algún tramo, del sistema o sin alta, al crearlo y al editarlo. */
    static void verificarEstado(ViajeDto viaje) {
        if (viaje.getEstado() == ASIGNADO && viaje.getTramos().stream()
                .noneMatch(t -> t.getChofer() != null || t.getChoferSinAlta() != null)) {
            throw new DatoInvalidoException("Para pasar a ASIGNADO, algún tramo tiene que tener chofer.");
        }
    }

    static void verificarCambioDeEstado(EstadoViaje antes, EstadoViaje despues) {
        if (antes != despues && !PASA_A.get(antes).contains(despues)) {
            throw new DatoInvalidoException("Un viaje " + antes + " no puede pasar a " + despues + ".");
        }
    }

    /**
     * Lo rendido no se cambia (D39). Si rindió el chofer principal (el que factura o, si no
     * hay factura, el que cobra), solo se pueden cambiar las observaciones. Si rindió otro,
     * su tramo queda fijo, el viaje no sale de FINALIZADO o CANCELADO_CON_COSTO y no cambia
     * quién cobra; si el que rindió es el que cobra, tampoco cambian las comisiones, porque
     * las debe todas (D36). Para corregir algo, se anula la rendición.
     *
     * @param rindieron los choferes con una rendición vigente de este viaje
     */
    static void verificarLoRendido(ViajeDto antes, ViajeDto despues, Set<Integer> rindieron) {
        if (rindieron.isEmpty()) return;

        Integer principal = choferPrincipal(antes);
        if (principal != null && rindieron.contains(principal)) {
            List<String> cambiaron = cambios(antes, despues);
            if (!cambiaron.isEmpty()) {
                throw new DatoInvalidoException("El chofer que factura ya rindió el viaje: solo se pueden "
                        + "cambiar las observaciones (cambió: " + String.join(", ", cambiaron) + ").");
            }
            return;
        }

        for (TramoDto tramo : antes.getTramos()) {
            if (tramo.getChofer() == null || !rindieron.contains(tramo.getChofer().id())) continue;
            TramoDto nuevo = despues.getTramos().stream()
                    .filter(t -> t.getOrden().equals(tramo.getOrden()))
                    .findFirst().orElse(null);
            if (nuevo == null) {
                throw new DatoInvalidoException("El tramo " + tramo.getOrden() + " ya está rendido: no se puede quitar.");
            }
            if (!huella(tramo).equals(huella(nuevo))) {
                throw new DatoInvalidoException("El tramo " + tramo.getOrden() + " ya está rendido: no se puede cambiar.");
            }
        }
        if (!RENDIBLES.contains(despues.getEstado())) {
            throw new DatoInvalidoException(
                    "El viaje tiene tramos rendidos: solo puede estar FINALIZADO o CANCELADO_CON_COSTO.");
        }
        if (!Objects.equals(quienCobra(antes), quienCobra(despues))) {
            throw new DatoInvalidoException("El viaje tiene tramos rendidos: no se puede cambiar quién cobra.");
        }
        Integer cobra = ViajeService.choferQueCobra(antes);
        if (cobra != null && rindieron.contains(cobra) && !comisiones(antes).equals(comisiones(despues))) {
            throw new DatoInvalidoException(
                    "El chofer que cobra ya rindió su parte: no se puede cambiar la comisión.");
        }
    }

    /** El que factura; si no hay factura, el que cobra; null si es la agencia. */
    static Integer choferPrincipal(ViajeDto viaje) {
        if (viaje.getEmisorFactura() == Viaje.Parte.CHOFER) return id(viaje.getChoferFactura());
        if (viaje.getEmisorFactura() == null) return ViajeService.choferQueCobra(viaje);
        return null;
    }

    /**
     * Los datos del viaje, normalizados para compararlos: uno por campo y uno por tramo. Las
     * observaciones no están porque se pueden cambiar siempre.
     */
    static Map<String, Object> campos(ViajeDto v) {
        Map<String, Object> campos = new LinkedHashMap<>();
        campos.put("cliente", v.getCliente() == null ? null : v.getCliente().id());
        campos.put("empresaPagadora", v.getEmpresaPagadora() == null ? null : v.getEmpresaPagadora().id());
        campos.put("clientePagador", v.getClientePagador() == null ? null : v.getClientePagador().id());
        campos.put("tipoviaje", v.getTipoviaje());
        campos.put("importe", numero(v.getImporte()));
        campos.put("comision", numero(v.getComision()));
        campos.put("estado", v.getEstado());
        campos.put("fecha", v.getFecha());
        campos.put("horaBusqueda", v.getHoraBusqueda());
        campos.put("horaLlegada", v.getHoraLlegada());
        campos.put("zonaOrigen", texto(v.getZonaOrigen()));
        campos.put("zonaDestino", texto(v.getZonaDestino()));
        campos.put("mediodepago", v.getMediodepago());
        campos.put("llevaFactura", v.getLlevaFactura());
        campos.put("numeroFactura", texto(v.getNumeroFactura()));
        campos.put("facturaHecha", v.getFacturaHecha());
        campos.put("emisorFactura", v.getEmisorFactura());
        campos.put("choferFactura", id(v.getChoferFactura()));
        campos.put("cobrado", v.getCobrado());
        campos.put("fechaCobro", v.getFechaCobro());
        campos.put("cobrador", v.getCobrador());
        campos.put("choferCobro", id(v.getChoferCobro()));
        campos.put("direcciones", v.getDomiciliosxviajes() == null ? List.of() : v.getDomiciliosxviajes().stream()
                .map(d -> d.getId().getOrden() + ":" + d.getDomicilio().getId())
                .sorted()
                .toList());
        for (TramoDto tramo : v.getTramos()) {
            campos.put("tramo " + tramo.getOrden(), huella(tramo));
        }
        return campos;
    }

    /**
     * Los datos del viaje como texto, para el historial (D40): los de {@link #campos}, las
     * observaciones y cada dato de cada tramo por separado ({@code tramo N: importe}).
     */
    static Map<String, String> detalle(ViajeDto v) {
        Map<String, String> detalle = new LinkedHashMap<>();
        campos(v).forEach((campo, valor) -> {
            if (valor instanceof Huella) return;
            detalle.put(campo, texto(valor));
        });
        detalle.put("observaciones", texto(v.getObservaciones()));
        for (TramoDto tramo : v.getTramos()) {
            Huella h = huella(tramo);
            String n = "tramo " + tramo.getOrden() + ": ";
            detalle.put(n + "chofer", texto(h.chofer()));
            detalle.put(n + "choferSinAlta", h.choferSinAlta());
            detalle.put(n + "zonaOrigen", h.zonaOrigen());
            detalle.put(n + "zonaDestino", h.zonaDestino());
            detalle.put(n + "importe", texto(h.importe()));
            detalle.put(n + "comision", texto(h.comision()));
            detalle.put(n + "pagado", texto(h.pagado()));
        }
        return detalle;
    }

    private static String texto(Object valor) {
        if (valor == null) return null;
        if (valor instanceof BigDecimal n) return n.toPlainString();
        if (valor instanceof List<?> lista) return lista.isEmpty() ? null : String.join(", ", lista.stream().map(String::valueOf).toList());
        return String.valueOf(valor);
    }

    /** Los campos que cambiaron, en el orden de {@link #campos}. */
    static List<String> cambios(ViajeDto antes, ViajeDto despues) {
        Map<String, Object> a = campos(antes);
        Map<String, Object> d = campos(despues);
        Set<String> nombres = new java.util.LinkedHashSet<>(a.keySet());
        nombres.addAll(d.keySet());
        return nombres.stream().filter(n -> !Objects.equals(a.get(n), d.get(n))).toList();
    }

    private record Huella(Integer chofer, String choferSinAlta, String zonaOrigen, String zonaDestino, BigDecimal importe,
                          BigDecimal comision, Boolean pagado) {
    }

    private static Huella huella(TramoDto t) {
        return new Huella(id(t.getChofer()), texto(t.getChoferSinAlta()), texto(t.getZonaOrigen()), texto(t.getZonaDestino()),
                numero(t.getImporte()), numero(t.getComision()), Boolean.TRUE.equals(t.getPagado()));
    }

    private static String quienCobra(ViajeDto viaje) {
        Viaje.Parte parte = viaje.getCobrador() != null ? viaje.getCobrador() : viaje.getEmisorFactura();
        return parte == null ? null : parte + ":" + ViajeService.choferQueCobra(viaje);
    }

    private static List<BigDecimal> comisiones(ViajeDto viaje) {
        List<BigDecimal> comisiones = new java.util.ArrayList<>();
        comisiones.add(numero(viaje.getComision()));
        viaje.getTramos().forEach(t -> comisiones.add(numero(t.getComision())));
        return comisiones;
    }

    private static Integer id(ChoferResumenDto chofer) {
        return chofer == null ? null : chofer.id();
    }

    /** Sin ceros de más: 73000.00 de la base y 73000 del pedido son iguales. */
    private static BigDecimal numero(BigDecimal n) {
        return n == null ? null : n.stripTrailingZeros();
    }

    private static String texto(String s) {
        return s == null || s.isBlank() ? null : s;
    }
}
