package com.tripservice.tripservice.Dto;

/**
 * Pedido de login. {@code agencia} es opcional: sin ella se entra a la de id más bajo
 * entre las activas de la cuenta (D28).
 */
public record LoginDto(String email, String contrasenia, Short agencia) {
}
