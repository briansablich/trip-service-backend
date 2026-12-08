package com.tripservice.tripservice.Dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.io.Serializable;

/**
 * Lo mínimo de un cliente para mostrarlo dentro de un viaje (S5): sin teléfono, email,
 * DNI ni domicilio. En un pedido alcanza con el {@code id}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ClienteResumenDto(Integer id, String nombres, String apellidos, EmpresaResumenDto empresa)
        implements Serializable {
}
