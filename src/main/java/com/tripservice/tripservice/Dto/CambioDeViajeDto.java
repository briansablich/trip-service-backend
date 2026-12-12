package com.tripservice.tripservice.Dto;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Un cambio de un viaje (D40). {@code campo} es el nombre del campo del viaje, {@code tramo
 * N: campo} para un tramo, o {@code alta}. Los valores van como texto; las referencias,
 * por id. Fecha en hora de Argentina (D31).
 */
public record CambioDeViajeDto(LocalDateTime fecha, UsuarioResumenDto autor, String campo, String antes,
                               String despues) implements Serializable {
}
