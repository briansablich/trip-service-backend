package com.tripservice.tripservice.Dto;

/** Pedido de {@code PUT /miembros/{id}/estado}: {@code false} da de baja, {@code true} reactiva. */
public record CambioDeEstadoDto(Boolean activa) {
}
