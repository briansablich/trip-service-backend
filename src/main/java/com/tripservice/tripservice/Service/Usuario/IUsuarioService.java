package com.tripservice.tripservice.Service.Usuario;

import com.tripservice.tripservice.Config.UsuarioAutenticado;
import com.tripservice.tripservice.Dto.CambioDeAgenciaDto;
import com.tripservice.tripservice.Dto.LoginDto;
import com.tripservice.tripservice.Dto.RegistroUsuarioDto;
import com.tripservice.tripservice.Dto.RenovacionDto;
import com.tripservice.tripservice.Dto.TokensDto;

public interface IUsuarioService {

    /** Login con email y contraseña, en la agencia pedida o la primera; abre una sesión de {@code jwt.duracion-sesion}. */
    TokensDto loguear(LoginDto login);

    /** Cambia un token de renovación por tokens nuevos, sin extender la sesión. */
    TokensDto renovar(RenovacionDto renovacion);

    /** Pasa la sesión a otra agencia de la misma cuenta, sin extenderla (D28). */
    TokensDto cambiarAgencia(CambioDeAgenciaDto cambio, UsuarioAutenticado usuario);

    /** Cierra la sesión del token de renovación, si es del usuario. */
    void salir(RenovacionDto renovacion, UsuarioAutenticado usuario);

    /** El dueño crea un usuario ADMIN o CHOFER de su agencia. */
    void registrarUsuario(RegistroUsuarioDto registro, UsuarioAutenticado duenio);
}
