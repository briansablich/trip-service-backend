package com.tripservice.tripservice.Dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * DTO for {@link com.tripservice.tripservice.Entity.Rendicionesxchofer}
 */
@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class RendicionesxchoferDto implements Serializable {
    private Long id;
    private ChoferResumenDto chofer;
    private Instant fecharendicion;
    private BigDecimal totalrendido;
    private String observaciones;
    private SistemaDto idsistema;

    private List<Long> viajesIds;
}