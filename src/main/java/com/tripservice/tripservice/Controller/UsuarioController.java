package com.tripservice.tripservice.Controller;

import com.tripservice.tripservice.Config.Permisos;
import org.springframework.security.access.prepost.PreAuthorize;
import com.tripservice.tripservice.Config.UsuarioAutenticado;
import com.tripservice.tripservice.Dto.LoginDto;
import com.tripservice.tripservice.Dto.RegistroUsuarioDto;
import com.tripservice.tripservice.Dto.RenovacionDto;
import com.tripservice.tripservice.Dto.TokensDto;
import com.tripservice.tripservice.Service.Usuario.IUsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/usuario")
class UsuarioController {

    private final IUsuarioService usuarioService;

    UsuarioController(IUsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PreAuthorize(Permisos.PUBLICO)
    @PostMapping("/loguear")
    public ResponseEntity<TokensDto> loguear(@RequestBody LoginDto login) {
        return ResponseEntity.ok(usuarioService.loguear(login));
    }

    @PreAuthorize(Permisos.PUBLICO)
    @PostMapping("/renovar")
    public ResponseEntity<TokensDto> renovar(@RequestBody RenovacionDto renovacion) {
        return ResponseEntity.ok(usuarioService.renovar(renovacion));
    }

    @PreAuthorize(Permisos.AUTENTICADO)
    @PostMapping("/salir")
    public ResponseEntity<Void> salir(@RequestBody RenovacionDto renovacion,
                                      @AuthenticationPrincipal UsuarioAutenticado usuario) {
        usuarioService.salir(renovacion, usuario);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize(Permisos.DUENIO)
    @PostMapping("/registrar")
    public ResponseEntity<Void> registrarUsuario(@RequestBody RegistroUsuarioDto registro,
                                                 @AuthenticationPrincipal UsuarioAutenticado duenio) {
        usuarioService.registrarUsuario(registro, duenio);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
