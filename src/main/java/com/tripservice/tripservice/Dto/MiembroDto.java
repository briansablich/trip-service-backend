package com.tripservice.tripservice.Dto;

/** Un miembro de la agencia, para la pantalla de usuarios y roles (A17). */
public record MiembroDto(Integer id, String email, String rol, Integer idChofer, Boolean activa) {
}
