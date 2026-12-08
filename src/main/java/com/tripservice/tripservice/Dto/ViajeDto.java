package com.tripservice.tripservice.Dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.tripservice.tripservice.Entity.Viaje;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * DTO for {@link com.tripservice.tripservice.Entity.Viaje}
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
    private ChoferResumenDto chofer;
    private ClienteResumenDto cliente;
    private String tipoviaje;
    private BigDecimal importe;
    private BigDecimal comision;
    private Viaje.EstadoViaje estado;
    private Instant fechahoraviaje;
    private Instant fechahorapedidoviaje;
    private Boolean pagado = false;
    private Integer factura;
    private String mediodepago;
}