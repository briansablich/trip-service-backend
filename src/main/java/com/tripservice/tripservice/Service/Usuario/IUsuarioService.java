package com.tripservice.tripservice.Service.Usuario;

import com.tripservice.tripservice.Dto.UsuarioDto;

public interface IUsuarioService {
    void registrarUsuario (UsuarioDto usuarioDto);
    boolean loguear (String email, String contraseniaIngresada);
}
