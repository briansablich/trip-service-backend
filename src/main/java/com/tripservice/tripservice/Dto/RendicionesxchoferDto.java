package com.tripservice.tripservice.Dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.tripservice.tripservice.Entity.Rendicionesxchofer;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;

import java.time.LocalDateTime;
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
    /** Cuándo se hizo, en horario de Argentina (P4). */
    private LocalDateTime fecha;
    /** Lo calcula el sistema (D8): positivo, la agencia le pagó al chofer; negativo, al revés. */
    private BigDecimal totalrendido;
    private Rendicionesxchofer.FormaDePago formaDePago;
    private UsuarioResumenDto autor;
    private String observaciones;
    private SistemaDto idsistema;
    /** VIGENTE o ANULADA; una anulada guarda fecha, autor y motivo (D38). */
    private Rendicionesxchofer.Estado estado;
    private LocalDateTime fechaAnulacion;
    private UsuarioResumenDto autorAnulacion;
    private String motivoAnulacion;
    private List<Long> movimientosIds;

    private List<Long> viajesIds;
}