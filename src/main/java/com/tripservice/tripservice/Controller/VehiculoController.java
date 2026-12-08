package com.tripservice.tripservice.Controller;

import com.tripservice.tripservice.Config.Permisos;
import org.springframework.security.access.prepost.PreAuthorize;
import com.tripservice.tripservice.Dto.VehiculoDto;
import com.tripservice.tripservice.Dto.ViajeDto;
import com.tripservice.tripservice.Entity.TiposVehiculo;
import com.tripservice.tripservice.Service.Vehiculo.IVehiculoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;

import java.util.List;

@RestController
@RequestMapping("/vehiculo")
class VehiculoController {

    private final IVehiculoService vehiculoService;

    VehiculoController(IVehiculoService vehiculoService) {
        this.vehiculoService = vehiculoService;
    }

    @PreAuthorize(Permisos.CUALQUIER_ROL)
    @GetMapping("/getporid/{id}")
    public ResponseEntity<VehiculoDto> getById(@PathVariable int id) {
        VehiculoDto vehiculoDto = vehiculoService.findById(id);
        if (vehiculoDto != null) return ResponseEntity.ok(vehiculoDto);
        return ResponseEntity.notFound().build();
    }

    @PreAuthorize(Permisos.DUENIO_O_ADMIN)
    @GetMapping("/getporpatente/{patente}")
    public ResponseEntity<VehiculoDto> getByPatente(@PathVariable String patente) {
        VehiculoDto vehiculoDto = vehiculoService.findByPatente(patente);
        if (vehiculoDto != null) return ResponseEntity.ok(vehiculoDto);
        return ResponseEntity.notFound().build();
    }

    @PreAuthorize(Permisos.DUENIO_O_ADMIN)
    @GetMapping("/getpage")
    public ResponseEntity<Page<VehiculoDto>> getPage(@PageableDefault(page = 0, size = 10) Pageable pageable) {
        return ResponseEntity.ok(vehiculoService.findPage(pageable));
    }

    @PreAuthorize(Permisos.DUENIO_O_ADMIN)
    @GetMapping("/getportipo")
    public ResponseEntity<List<VehiculoDto>> getByTipo(@RequestParam TiposVehiculo tipo) {
        List<VehiculoDto> vehiculoDto = vehiculoService.findByTipoVehiculo(tipo);
        return ResponseEntity.ok(vehiculoDto);
    }

    @PreAuthorize(Permisos.DUENIO_O_ADMIN)
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Boolean> deleteById(@PathVariable int id) {
        boolean deleted = vehiculoService.deleteById(id);
        return ResponseEntity.ok(deleted);
    }

    @PreAuthorize(Permisos.DUENIO_O_ADMIN)
    @DeleteMapping("/deleteporpatente/{patente}")
    public ResponseEntity<Boolean> deleteByPatente(@PathVariable String patente) {
        boolean deleted = vehiculoService.deleteByPatente(patente);
        return ResponseEntity.ok(deleted);
    }

    @PreAuthorize(Permisos.DUENIO_O_ADMIN)
    @PostMapping("/guardar")
    public ResponseEntity<Boolean> saveVehiculo(@RequestBody VehiculoDto vehiculoDto) {
        boolean result = vehiculoService.save(vehiculoDto);
        if (result) {
            // 201 Created es más preciso para un POST exitoso
            return ResponseEntity.status(HttpStatus.CREATED).body(true);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(false);
        }
    }
}
