package com.tripservice.tripservice.Dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.tripservice.tripservice.Entity.Rendicionesxchofer;

import java.io.Serializable;
import java.util.List;

/**
 * Pedido para crear una rendición (D36): el chofer, los viajes y los movimientos manuales
 * (D38) que se le rinden; puede no haber ninguno. El total no se recibe: lo calcula el sistema (D8, P2).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record RendicionNuevaDto(ChoferResumenDto chofer, List<Long> viajes, List<Long> movimientos,
                                Rendicionesxchofer.FormaDePago formaDePago, String observaciones)
        implements Serializable {
}
