package com.tripservice.tripservice.Controller;

import com.tripservice.tripservice.Config.Permisos;
import com.tripservice.tripservice.Config.UsuarioAutenticado;
import com.tripservice.tripservice.Dto.CambioDeAgenciaDto;
import com.tripservice.tripservice.Dto.TokensDto;
import com.tripservice.tripservice.Service.Usuario.IUsuarioService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** La sesión del usuario. Rutas con la nomenclatura de D29. */
@RestController
@RequestMapping("/sesiones")
class SesionController {

    private final IUsuarioService usuarioService;

    SesionController(IUsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    /** Pasa la sesión a otra agencia de la cuenta (selector de agencia, D28). */
    @PreAuthorize(Permisos.AUTENTICADO)
    @PutMapping("/agencia")
    public ResponseEntity<TokensDto> cambiarAgencia(@RequestBody CambioDeAgenciaDto cambio,
                                                    @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.ok(usuarioService.cambiarAgencia(cambio, usuario));
    }
}
