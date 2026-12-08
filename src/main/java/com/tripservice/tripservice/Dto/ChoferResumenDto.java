package com.tripservice.tripservice.Dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.io.Serializable;

/**
 * Lo mínimo de un chofer para mostrarlo dentro de un viaje o una rendición (S5).
 * En un pedido alcanza con el {@code id}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ChoferResumenDto(Integer id, String nombres, String apellidos) implements Serializable {
}
