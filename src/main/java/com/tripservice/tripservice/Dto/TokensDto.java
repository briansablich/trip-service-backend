package com.tripservice.tripservice.Dto;

import java.time.Instant;

/**
 * Respuesta del login y de la renovación (D25). El token de acceso va en cada pedido
 * ({@code Authorization: Bearer ...}); cuando vence, el de renovación se cambia por uno
 * nuevo en {@code /usuario/renovar}, hasta {@code venceSesion}.
 */
public record TokensDto(String tokenAcceso, Instant venceAcceso, String tokenRenovacion, Instant venceSesion) {
}
