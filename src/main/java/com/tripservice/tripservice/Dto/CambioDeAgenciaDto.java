package com.tripservice.tripservice.Dto;

/** Pedido de {@code PUT /sesiones/agencia}: la agencia a la que se pasa y el token de renovación de la sesión. */
public record CambioDeAgenciaDto(Short agencia, String tokenRenovacion) {
}
