package com.tripservice.tripservice.Dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.tripservice.tripservice.Entity.Viaje;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * DTO for {@link com.tripservice.tripservice.Entity.Viaje}
 * <p>Alta rápida (D32): obligatorios {@code cliente} (el pasajero), un pagador
 * ({@code empresaPagadora} o {@code clientePagador}, no los dos), {@code fecha},
 * {@code horaBusqueda}, y para el origen y el destino la zona o la dirección. En
 * {@code domiciliosxviajes}, la de orden 1 es el origen y la de orden más alto, el destino.
 * Fecha y horas en horario de Argentina (D31).</p>
 * <p>Al chofer, el importe del viaje no se le muestra y la comisión es la de sus tramos
 * (D34).</p>
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ViajeDto implements Serializable {
    private SistemaDto idsistema;
    private Set<DomiciliosxviajeDto> domiciliosxviajes = new LinkedHashSet<>();
    private Long id;
    /** Uno o más; sin tramos, el viaje queda con uno sin chofer (D34). */
    private List<TramoDto> tramos;
    private ClienteResumenDto cliente;
    private EmpresaResumenDto empresaPagadora;
    private ClienteResumenDto clientePagador;
    private Viaje.TipoViaje tipoviaje;
    private BigDecimal importe;
    private BigDecimal comision;
    private Viaje.EstadoViaje estado;
    private LocalDate fecha;
    private LocalTime horaBusqueda;
    private LocalTime horaLlegada;
    private String zonaOrigen;
    private String zonaDestino;
    private String observaciones;
    private Viaje.MedioDePago mediodepago;
    // Factura y cobro (D33).
    private Boolean llevaFactura;
    private String numeroFactura;
    private Boolean facturaHecha;
    private Viaje.Parte emisorFactura;
    private ChoferResumenDto choferFactura;
    private Boolean cobrado;
    private LocalDate fechaCobro;
    private Viaje.Parte cobrador;
    private ChoferResumenDto choferCobro;
    /** Solo en las respuestas: el viaje ya está en una rendición (D7). Al recibir se ignora. */
    private Boolean rendido;
}