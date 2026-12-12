package com.tripservice.tripservice.Dto;

import com.tripservice.tripservice.Entity.Viaje;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Lo que un viaje sin rendir le suma (positivo: la agencia le debe) o le resta (negativo:
 * él le debe a la agencia) al saldo de un chofer (D36). Si falta un dato para calcularlo,
 * {@code importe} y {@code cobra} vienen vacíos y {@code falta} dice qué.
 */
public record MovimientoDto(Long viaje, LocalDate fecha, LocalTime horaBusqueda, String zonaOrigen,
                            String zonaDestino, Viaje.EstadoViaje estado, Cobra cobra, BigDecimal importe,
                            String falta) implements Serializable {

    /** Quién cobra el viaje, visto desde el chofer del saldo. */
    public enum Cobra {
        AGENCIA,
        EL_CHOFER,
        OTRO_CHOFER
    }
}
