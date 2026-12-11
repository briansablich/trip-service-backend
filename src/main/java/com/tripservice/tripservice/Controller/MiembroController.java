package com.tripservice.tripservice.Controller;

import com.tripservice.tripservice.Config.Permisos;
import com.tripservice.tripservice.Config.UsuarioAutenticado;
import com.tripservice.tripservice.Dto.CambioDeEstadoDto;
import com.tripservice.tripservice.Dto.CambioDeRolDto;
import com.tripservice.tripservice.Dto.MiembroDto;
import com.tripservice.tripservice.Service.Usuario.IMiembroService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Usuarios y roles de la agencia (A17), solo el dueño. Rutas con la nomenclatura de D29. */
@RestController
@RequestMapping("/miembros")
class MiembroController {

    private final IMiembroService miembroService;

    MiembroController(IMiembroService miembroService) {
        this.miembroService = miembroService;
    }

    @PreAuthorize(Permisos.DUENIO)
    @GetMapping
    public ResponseEntity<List<MiembroDto>> listar(@AuthenticationPrincipal UsuarioAutenticado duenio) {
        return ResponseEntity.ok(miembroService.listar(duenio.idSistema()));
    }

    @PreAuthorize(Permisos.DUENIO)
    @PutMapping("/{id}/rol")
    public ResponseEntity<MiembroDto> cambiarRol(@PathVariable Integer id, @RequestBody CambioDeRolDto cambio,
                                                 @AuthenticationPrincipal UsuarioAutenticado duenio) {
        return ResponseEntity.ok(miembroService.cambiarRol(id, cambio, duenio.idSistema()));
    }

    @PreAuthorize(Permisos.DUENIO)
    @PutMapping("/{id}/estado")
    public ResponseEntity<MiembroDto> cambiarEstado(@PathVariable Integer id, @RequestBody CambioDeEstadoDto cambio,
                                                    @AuthenticationPrincipal UsuarioAutenticado duenio) {
        return ResponseEntity.ok(miembroService.cambiarEstado(id, cambio, duenio.idSistema()));
    }
}
