package com.tripservice.tripservice.Dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * DTO for {@link com.tripservice.tripservice.Entity.Rendicionesxchofer}
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class RendicionesxchoferDto implements Serializable {
    private Long id;
    private ChoferDto chofer;
    private Instant fecharendicion;
    private BigDecimal totalrendido;
    private String observaciones;
    private SistemaDto idsistema;
}