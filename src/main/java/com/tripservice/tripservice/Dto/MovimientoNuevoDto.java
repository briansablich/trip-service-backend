package com.tripservice.tripservice.Dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.tripservice.tripservice.Entity.Movimiento;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Pedido para cargar un movimiento manual (D38). Obligatorios: tipo, importe (distinto de 0)
 * y motivo. Sin fecha, la de hoy. {@code viaje} es opcional y tiene que tener un tramo del
 * chofer.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record MovimientoNuevoDto(Movimiento.Tipo tipo, LocalDate fecha, BigDecimal importe, String motivo,
                                 Long viaje) implements Serializable {
}
