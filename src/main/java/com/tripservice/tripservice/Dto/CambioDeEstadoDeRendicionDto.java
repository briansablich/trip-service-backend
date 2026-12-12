package com.tripservice.tripservice.Dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.tripservice.tripservice.Entity.Rendicionesxchofer;

import java.io.Serializable;

/** Anular una rendición (D38): estado {@code ANULADA} y el motivo. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CambioDeEstadoDeRendicionDto(Rendicionesxchofer.Estado estado, String motivo) implements Serializable {
}
