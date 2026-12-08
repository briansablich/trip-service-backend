package com.tripservice.tripservice.Dto;

/**
 * Alta de un usuario por el dueño. La agencia sale del token del dueño.
 *
 * @param rol      ADMIN o CHOFER
 * @param idChofer ficha de chofer de la agencia: obligatoria para CHOFER, opcional para ADMIN
 */
public record RegistroUsuarioDto(String email, String contrasenia, String rol, Integer idChofer) {
}
