package com.tripservice.tripservice.Controller;

import com.tripservice.tripservice.Dto.ChoferDto;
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
@RequestMapping("/viaje")
class ViajeController {

    private final IViajeService viajeService;

    ViajeController(IViajeService viajeService) {
        this.viajeService = viajeService;
    }

    @GetMapping("/findall")
    public ResponseEntity<List<ViajeDto>> findAll() {
        return ResponseEntity.ok(viajeService.findAll());
    }

    @GetMapping("/findpage")
    public ResponseEntity<Page<ViajeDto>> getViajes(@PageableDefault(page = 0, size = 10) Pageable pageable) {
        return ResponseEntity.ok(viajeService.findPageOrderByFechahoraviaje(pageable));
    }

    @GetMapping("/getentrefecha/{fecha1}/{fecha2}")
    public ResponseEntity<Page<ViajeDto>> findById(@PathVariable LocalDate fecha1, @PathVariable LocalDate fecha2, Pageable pageable) {
        return ResponseEntity.ok(viajeService.findByEntreFechahoraviaje(fecha1, fecha2, pageable));
    }

    @GetMapping("/getenfecha/{fecha1}")
    public ResponseEntity<Page<ViajeDto>> findById(@PathVariable LocalDate fecha1, Pageable pageable) {
        return ResponseEntity.ok(viajeService.findByFechahoraviajeEspecifica(fecha1, pageable));
    }

    // Este devuelve List porque no recibe Pageable en los parámetros
    @GetMapping("/getallrendicionporchofer/{idchofer}/{incluir}")
    public ResponseEntity<List<ViajeDto>> findRendicionByChoferId(@PathVariable Integer idchofer, @PathVariable boolean incluir) {
        return ResponseEntity.ok(viajeService.findViajesRendidos(idchofer, incluir));
    }

    @GetMapping("/getpageporidempresa/{id}")
    public ResponseEntity<Page<ViajeDto>> findByEmpresa(@PathVariable Integer id, Pageable pageable) {
        return ResponseEntity.ok(viajeService.findByEmpresa(id, pageable));
    }

    @GetMapping("/getpageporidcliente/{id}")
    public ResponseEntity<Page<ViajeDto>> findById(@PathVariable Integer id, Pageable pageable) {
        return ResponseEntity.ok(viajeService.findAllByCliente(id, pageable));
    }

    @GetMapping("/getporid/{id}")
    public ResponseEntity<ViajeDto> findById(@PathVariable Long id) {
        return ResponseEntity.ok(viajeService.findById(id));
    }

    @DeleteMapping("/deleteporid/{id}")
    public ResponseEntity<Void> deleteViajeById(@PathVariable Long id) {
        viajeService.deleteById(id);
        // 204 No Content es el estándar para borrado exitoso
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/getpageporchofer/{idchofer}")
    public ResponseEntity<Page<ViajeDto>> getViajesByChofer(@PathVariable Integer idchofer, Pageable pageable) {
        return ResponseEntity.ok(viajeService.findByChofer(idchofer, pageable));
    }

    @PostMapping("/guardar")
    public ResponseEntity<Boolean> saveViaje(@RequestBody ViajeDto viajeDto) {
        boolean result = viajeService.save(viajeDto);
        if (result) {
            // 201 Created es más preciso para un POST exitoso
            return ResponseEntity.status(HttpStatus.CREATED).body(true);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(false);
        }
    }
}
