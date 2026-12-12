package com.tripservice.tripservice.Dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.tripservice.tripservice.Entity.Rendicionesxchofer;

import java.io.Serializable;
import java.util.List;

/**
 * Pedido para crear una rendición (D36): el chofer y los viajes que se le rinden, que
 * pueden ser ninguno. El total no se recibe: lo calcula el sistema (D8, P2).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record RendicionNuevaDto(ChoferResumenDto chofer, List<Long> viajes,
                                Rendicionesxchofer.FormaDePago formaDePago, String observaciones)
        implements Serializable {
}
