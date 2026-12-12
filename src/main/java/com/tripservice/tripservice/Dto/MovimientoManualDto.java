package com.tripservice.tripservice.Dto;

import com.tripservice.tripservice.Entity.Movimiento;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Movimiento manual del saldo (D38): positivo, la agencia le debe al chofer; negativo, el
 * chofer le debe a la agencia. {@code viaje}, si lo hay, es el viaje al que se refiere.
 */
public record MovimientoManualDto(Long id, Movimiento.Tipo tipo, LocalDate fecha, BigDecimal importe, String motivo,
                                  Long viaje, UsuarioResumenDto autor) implements Serializable {
}
