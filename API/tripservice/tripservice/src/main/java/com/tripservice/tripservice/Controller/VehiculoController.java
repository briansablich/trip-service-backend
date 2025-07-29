package com.tripservice.tripservice.Controller;

import com.tripservice.tripservice.Entity.TiposVehiculo;
import com.tripservice.tripservice.Entity.Vehiculo;
import com.tripservice.tripservice.Service.IVehiculoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/vehiculos")
class VehiculoController {

    private final IVehiculoService vehiculoService;

    VehiculoController(IVehiculoService vehiculoService) {
        this.vehiculoService = vehiculoService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Vehiculo> getById(@PathVariable int id) {
        Vehiculo vehiculo = vehiculoService.findById(id);
        if (vehiculo != null) return ResponseEntity.ok(vehiculo);
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/patente/{patente}")
    public ResponseEntity<Vehiculo> getByPatente(@PathVariable String patente) {
        Vehiculo vehiculo = vehiculoService.findByPatente(patente);
        if (vehiculo != null) return ResponseEntity.ok(vehiculo);
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable int id) {
        boolean deleted = vehiculoService.deleteById(id);
        return deleted ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/patente/{patente}")
    public ResponseEntity<Void> deleteByPatente(@PathVariable String patente) {
        boolean deleted = vehiculoService.deleteByPatente(patente);
        return deleted ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }

    @GetMapping
    public ResponseEntity<List<Vehiculo>> getAll() {
        List<Vehiculo> vehiculos = vehiculoService.findAll();
        return ResponseEntity.ok(vehiculos);
    }

    @GetMapping("/tipo")
    public ResponseEntity<List<Vehiculo>> getByTipo(@RequestParam TiposVehiculo tipo) {
        List<Vehiculo> vehiculos = vehiculoService.findByTipoVehiculo(tipo);
        return ResponseEntity.ok(vehiculos);
    }

}
