package com.tripservice.tripservice.Service.Rendicion;

import com.tripservice.tripservice.Dto.MovimientoDto;
import com.tripservice.tripservice.Dto.MovimientoDto.Cobra;
import com.tripservice.tripservice.Entity.Chofer;
import com.tripservice.tripservice.Entity.Tramo;
import com.tripservice.tripservice.Entity.Viaje;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * Lo que un viaje le suma o le resta al saldo de un chofer con la agencia (D36). Sin base de
 * datos: solo mira el viaje.
 * <ul>
 *   <li>Cobra la agencia: le debe al chofer sus partes menos sus comisiones.</li>
 *   <li>Cobra el chofer: le debe a la agencia toda la comisión del viaje, aunque esté
 *       repartida entre los tramos (la factura se la pagan a él).</li>
 *   <li>Cobra otro chofer: nada con la agencia (D6); se arreglan entre ellos.</li>
 * </ul>
 * Quién cobra: el indicado en el viaje o, si no hay, el que factura (D35).
 */
final class Movimientos {

    /** Los estados que entran en el saldo y en la rendición (Q13). */
    static final Set<Viaje.EstadoViaje> ESTADOS_QUE_CUENTAN =
            Set.of(Viaje.EstadoViaje.FINALIZADO, Viaje.EstadoViaje.CANCELADO_CON_COSTO);

    private Movimientos() {
    }

    /** {@code importe} y {@code cobra} vacíos si falta un dato; {@code falta} dice cuál. */
    record MovimientoDeViaje(Cobra cobra, BigDecimal importe, String falta) {
        static MovimientoDeViaje incompleto(String falta) {
            return new MovimientoDeViaje(null, null, falta);
        }
    }

    static MovimientoDeViaje calcular(Viaje viaje, Integer idChofer) {
        Viaje.Parte parte = viaje.getCobrador() != null ? viaje.getCobrador() : viaje.getEmisorFactura();
        Chofer quienCobra = viaje.getCobrador() != null ? viaje.getChoferCobro() : viaje.getChoferFactura();
        if (parte == null) return MovimientoDeViaje.incompleto("quién cobra el viaje");

        if (parte == Viaje.Parte.AGENCIA) {
            List<Tramo> suyos = viaje.getTramos().stream()
                    .filter(t -> t.getChofer() != null && idChofer.equals(t.getChofer().getId()))
                    .toList();
            BigDecimal neto = BigDecimal.ZERO;
            for (Tramo tramo : suyos) {
                if (tramo.getImporte() == null) return MovimientoDeViaje.incompleto("el importe de su tramo");
                if (tramo.getComision() == null) return MovimientoDeViaje.incompleto("la comisión de su tramo");
                neto = neto.add(tramo.getImporte()).subtract(tramo.getComision());
            }
            return new MovimientoDeViaje(Cobra.AGENCIA, neto, null);
        }
        if (quienCobra != null && idChofer.equals(quienCobra.getId())) {
            if (viaje.getComision() == null) return MovimientoDeViaje.incompleto("la comisión del viaje");
            return new MovimientoDeViaje(Cobra.EL_CHOFER, viaje.getComision().negate(), null);
        }
        return new MovimientoDeViaje(Cobra.OTRO_CHOFER, BigDecimal.ZERO, null);
    }

    static MovimientoDto aDto(Viaje viaje, MovimientoDeViaje movimiento) {
        return new MovimientoDto(viaje.getId(), viaje.getFecha(), viaje.getHoraBusqueda(), viaje.getZonaOrigen(),
                viaje.getZonaDestino(), viaje.getEstado(), movimiento.cobra(), movimiento.importe(),
                movimiento.falta());
    }
}
