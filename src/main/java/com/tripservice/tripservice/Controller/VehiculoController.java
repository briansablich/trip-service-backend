package com.tripservice.tripservice.Controller;

import com.tripservice.tripservice.Dto.VehiculoDto;
import com.tripservice.tripservice.Dto.ViajeDto;
import com.tripservice.tripservice.Entity.TiposVehiculo;
import com.tripservice.tripservice.Service.Vehiculo.IVehiculoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/vehiculo")
class VehiculoController {

    private final IVehiculoService vehiculoService;

    VehiculoController(IVehiculoService vehiculoService) {
        this.vehiculoService = vehiculoService;
    }

    @GetMapping("/getporid/{id}")
    public ResponseEntity<VehiculoDto> getById(@PathVariable int id) {
        VehiculoDto vehiculoDto = vehiculoService.findById(id);
        if (vehiculoDto != null) return ResponseEntity.ok(vehiculoDto);
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/getporpatente/{patente}")
    public ResponseEntity<VehiculoDto> getByPatente(@PathVariable String patente) {
        VehiculoDto vehiculoDto = vehiculoService.findByPatente(patente);
        if (vehiculoDto != null) return ResponseEntity.ok(vehiculoDto);
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/getall")
    public ResponseEntity<List<VehiculoDto>> getAll() {
        List<VehiculoDto> vehiculoDto = vehiculoService.findAll();
        return ResponseEntity.ok(vehiculoDto);
    }

    @GetMapping("/getportipo")
    public ResponseEntity<List<VehiculoDto>> getByTipo(@RequestParam TiposVehiculo tipo) {
        List<VehiculoDto> vehiculoDto = vehiculoService.findByTipoVehiculo(tipo);
        return ResponseEntity.ok(vehiculoDto);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Boolean> deleteById(@PathVariable int id) {
        boolean deleted = vehiculoService.deleteById(id);
        return ResponseEntity.ok(deleted);
    }

    @DeleteMapping("/deleteporpatente/{patente}")
    public ResponseEntity<Boolean> deleteByPatente(@PathVariable String patente) {
        boolean deleted = vehiculoService.deleteByPatente(patente);
        return ResponseEntity.ok(deleted);
    }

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
