package com.tripservice.tripservice.Controller;

import com.tripservice.tripservice.Config.Permisos;
import org.springframework.security.access.prepost.PreAuthorize;
import com.tripservice.tripservice.Dto.CambioDeViajeDto;
import com.tripservice.tripservice.Dto.ViajeDto;
import com.tripservice.tripservice.Service.Viaje.IViajeService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
class ViajeController {

    private final IViajeService viajeService;

    ViajeController(IViajeService viajeService) {
        this.viajeService = viajeService;
    }

    @PreAuthorize(Permisos.DUENIO_O_ADMIN)
    @GetMapping("/viaje/findpage")
    public ResponseEntity<Page<ViajeDto>> getViajes(@PageableDefault(page = 0, size = 10) Pageable pageable) {
        return ResponseEntity.ok(viajeService.findPageOrderByFechahoraviaje(pageable));
    }

    @PreAuthorize(Permisos.DUENIO_O_ADMIN)
    @GetMapping("/viaje/getentrefecha/{fecha1}/{fecha2}")
    public ResponseEntity<Page<ViajeDto>> findById(@PathVariable LocalDate fecha1, @PathVariable LocalDate fecha2, Pageable pageable) {
        return ResponseEntity.ok(viajeService.findByEntreFechahoraviaje(fecha1, fecha2, pageable));
    }

    @PreAuthorize(Permisos.DUENIO_O_ADMIN)
    @GetMapping("/viaje/getenfecha/{fecha1}")
    public ResponseEntity<Page<ViajeDto>> findById(@PathVariable LocalDate fecha1, Pageable pageable) {
        return ResponseEntity.ok(viajeService.findByFechahoraviajeEspecifica(fecha1, pageable));
    }

    // Este devuelve List porque no recibe Pageable en los parámetros
    @PreAuthorize(Permisos.DUENIO_O_ADMIN + " or @permisos.esSuFicha(#idchofer)")
    @GetMapping("/viaje/getallrendicionporchofer/{idchofer}/{incluir}")
    public ResponseEntity<List<ViajeDto>> findRendicionByChoferId(@PathVariable Integer idchofer, @PathVariable boolean incluir) {
        return ResponseEntity.ok(viajeService.findViajesRendidos(idchofer, incluir));
    }

    @PreAuthorize(Permisos.DUENIO_O_ADMIN)
    @GetMapping("/viaje/getpageporidempresa/{id}")
    public ResponseEntity<Page<ViajeDto>> findByEmpresa(@PathVariable Integer id, Pageable pageable) {
        return ResponseEntity.ok(viajeService.findByEmpresa(id, pageable));
    }

    @PreAuthorize(Permisos.DUENIO_O_ADMIN)
    @GetMapping("/viaje/getpageporidcliente/{id}")
    public ResponseEntity<Page<ViajeDto>> findById(@PathVariable Integer id, Pageable pageable) {
        return ResponseEntity.ok(viajeService.findAllByCliente(id, pageable));
    }

    @PreAuthorize(Permisos.CUALQUIER_ROL)
    @GetMapping("/viaje/getporid/{id}")
    public ResponseEntity<ViajeDto> findById(@PathVariable Long id) {
        return ResponseEntity.ok(viajeService.findById(id));
    }

    @PreAuthorize(Permisos.DUENIO_O_ADMIN + " or @permisos.esSuFicha(#idchofer)")
    @GetMapping("/viaje/getpageporchofer/{idchofer}")
    public ResponseEntity<Page<ViajeDto>> getViajesByChofer(@PathVariable Integer idchofer, Pageable pageable) {
        return ResponseEntity.ok(viajeService.findByChofer(idchofer, pageable));
    }

    @PreAuthorize(Permisos.DUENIO_O_ADMIN)
    @PostMapping("/viaje/guardar")
    public ResponseEntity<Boolean> saveViaje(@RequestBody ViajeDto viajeDto) {
        boolean result = viajeService.save(viajeDto);
        if (result) {
            // 201 Created es más preciso para un POST exitoso
            return ResponseEntity.status(HttpStatus.CREATED).body(true);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(false);
        }
    }

    // Rutas nuevas (D29): crean y editan, y devuelven el viaje. /viaje/guardar sigue por ahora.

    @PreAuthorize(Permisos.DUENIO_O_ADMIN)
    @PostMapping("/viajes")
    public ResponseEntity<ViajeDto> crear(@RequestBody ViajeDto viajeDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(viajeService.crear(viajeDto));
    }

    @PreAuthorize(Permisos.DUENIO_O_ADMIN)
    @PutMapping("/viajes/{id}")
    public ResponseEntity<ViajeDto> editar(@PathVariable Long id, @RequestBody ViajeDto viajeDto) {
        return ResponseEntity.ok(viajeService.editar(id, viajeDto));
    }

    /** El historial de cambios del viaje (D40). El chofer, de sus viajes y solo de lo que ve. */
    @PreAuthorize(Permisos.CUALQUIER_ROL)
    @GetMapping("/viajes/{id}/cambios")
    public ResponseEntity<Page<CambioDeViajeDto>> cambios(@PathVariable Long id, Pageable pageable) {
        return ResponseEntity.ok(viajeService.cambios(id, pageable));
    }
}
