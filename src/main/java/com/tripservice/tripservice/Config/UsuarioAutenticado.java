package com.tripservice.tripservice.Config;

/**
 * Quién hace el pedido, tal como lo dice su token de acceso: usuario, agencia, rol
 * (OWNER, ADMIN o CHOFER) y ficha de chofer si la tiene. Lo usan los controllers
 * con {@code @AuthenticationPrincipal}.
 */
public record UsuarioAutenticado(Integer idUsuario, Short idSistema, String rol, Integer idChofer) {
}
