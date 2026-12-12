package com.tripservice.tripservice.Dto;

import java.io.Serializable;

/** Quién hizo algo (por ejemplo, el autor de una rendición): solo id y email. */
public record UsuarioResumenDto(Integer id, String email) implements Serializable {
}
