package com.tripservice.tripservice.Controller;

import com.tripservice.tripservice.Dto.UsuarioDto;
import com.tripservice.tripservice.Service.Usuario.IUsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("/usuario")
class UsuarioController {

    private final IUsuarioService usuarioService;

    UsuarioController(IUsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping("/loguear")
    public ResponseEntity<Void> loguear(@RequestBody UsuarioDto usuarioDto) {
        usuarioService.loguear(usuarioDto.getEmail(),usuarioDto.getContrasenia());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/registrar")
    public ResponseEntity<Void> registrarUsuario(@RequestBody UsuarioDto usuarioDto) {
        usuarioService.registrarUsuario(usuarioDto);
        return  ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
