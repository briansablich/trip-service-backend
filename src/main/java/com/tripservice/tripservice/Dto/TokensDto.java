package com.tripservice.tripservice.Dto;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Respuesta del login, de la renovación y del cambio de agencia (D25, D28). El token de
 * acceso va en cada pedido ({@code Authorization: Bearer ...}); cuando vence, el de
 * renovación se cambia por uno nuevo en {@code /usuario/renovar}, hasta {@code venceSesion}.
 * {@code agencia} es la agencia con la que se entró y {@code agencias}, todas las activas
 * de la cuenta. Los vencimientos, en horario de Argentina (D31).
 */
public record TokensDto(String tokenAcceso, OffsetDateTime venceAcceso, String tokenRenovacion,
                        OffsetDateTime venceSesion,
                        Short agencia, List<AgenciaDeLaCuentaDto> agencias) {
}
