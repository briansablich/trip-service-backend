package com.tripservice.tripservice.Controller;

import com.tripservice.tripservice.Config.Permisos;
import com.tripservice.tripservice.Dto.RendicionNuevaDto;
import com.tripservice.tripservice.Dto.RendicionesxchoferDto;
import com.tripservice.tripservice.Dto.SaldoDto;
import com.tripservice.tripservice.Service.Rendicion.IRendicionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** Saldo del chofer y rendiciones nuevas (D36), con las rutas de D29. */
@RestController
class RendicionController {

    private final IRendicionService rendicionService;

    RendicionController(IRendicionService rendicionService) {
        this.rendicionService = rendicionService;
    }

    /** Solo el dueño hace rendiciones (Q4). */
    @PreAuthorize(Permisos.DUENIO)
    @PostMapping("/rendiciones")
    public ResponseEntity<RendicionesxchoferDto> crear(@RequestBody RendicionNuevaDto pedido) {
        return ResponseEntity.status(HttpStatus.CREATED).body(rendicionService.crear(pedido));
    }

    @PreAuthorize(Permisos.DUENIO_O_ADMIN + " or @permisos.esSuFicha(#id)")
    @GetMapping("/choferes/{id}/saldo")
    public ResponseEntity<SaldoDto> saldo(@PathVariable Integer id) {
        return ResponseEntity.ok(rendicionService.saldo(id));
    }
}
