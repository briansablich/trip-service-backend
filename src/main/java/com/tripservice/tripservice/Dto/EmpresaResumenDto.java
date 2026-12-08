package com.tripservice.tripservice.Dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.io.Serializable;

/**
 * Lo mínimo de una empresa para mostrarla dentro de un cliente o un viaje (S5).
 * En un pedido alcanza con el {@code id}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record EmpresaResumenDto(Integer id, String nombre) implements Serializable {
}
