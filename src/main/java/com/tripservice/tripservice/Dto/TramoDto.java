package com.tripservice.tripservice.Dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * DTO for {@link com.tripservice.tripservice.Entity.Tramo} (D34). El orden empieza en 1;
 * sin zonas, son las del viaje. Al chofer solo se le muestran el importe y la comisión de
 * sus tramos.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class TramoDto implements Serializable {
    private Short orden;
    private ChoferResumenDto chofer;
    /** El nombre de un chofer que no está en el sistema, en vez de {@code chofer} (D39). */
    private String choferSinAlta;
    private String zonaOrigen;
    private String zonaDestino;
    private BigDecimal importe;
    private BigDecimal comision;
    private Boolean pagado;
    /** Solo en las respuestas: el chofer del tramo ya rindió su parte (D39). Al recibir se ignora. */
    private Boolean rendido;
}
