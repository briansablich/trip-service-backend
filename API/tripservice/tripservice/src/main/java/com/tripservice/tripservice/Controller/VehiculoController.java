package com.tripservice.tripservice.Controller;

import com.tripservice.tripservice.Dto.VehiculoDto;
import com.tripservice.tripservice.Entity.TiposVehiculo;
import com.tripservice.tripservice.Service.Vehiculo.IVehiculoService;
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
    public ResponseEntity<Void> deleteById(@PathVariable int id) {
        boolean deleted = vehiculoService.deleteById(id);
        return deleted ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/deleteporpatente/{patente}")
    public ResponseEntity<Void> deleteByPatente(@PathVariable String patente) {
        boolean deleted = vehiculoService.deleteByPatente(patente);
        return deleted ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }
}
