package com.tripservice.tripservice.Controller;

import com.tripservice.tripservice.Dto.*;
import com.tripservice.tripservice.Entity.TiposVehiculo;
import com.tripservice.tripservice.Service.Chofer.IChoferService;
import com.tripservice.tripservice.Service.Cliente.IClienteService;
import com.tripservice.tripservice.Service.Vehiculo.IVehiculoService;
import com.tripservice.tripservice.Service.Usuario.IUsuarioService;
import com.tripservice.tripservice.Service.Usuario.UsuarioService;
import com.tripservice.tripservice.Service.Viaje.IViajeService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/prueba")
class prueba {

    private final IVehiculoService vehiculoService;
    private final IUsuarioService usuarioService;
    private final IViajeService viajeService;
    private final IClienteService clienteService;
    private final IChoferService choferService;

    prueba(IVehiculoService vehiculoService, UsuarioService usuarioService, IViajeService viajeService, IClienteService clienteService, IChoferService choferService) {
        this.vehiculoService = vehiculoService;
        this.usuarioService = usuarioService;
        this.viajeService = viajeService;
        this.clienteService = clienteService;
        this.choferService = choferService;
    }

    //endpoints viajes
    @GetMapping("/viajes")
    public ResponseEntity<List<ViajeDto>> findAll(){
        return ResponseEntity.ok(viajeService.findAll());
    }

    @GetMapping(value = "/viajes", params = {"page", "size"})
    public List<ViajeDto> getViajes(Pageable pageable) {
        return viajeService.findPageOrderByFechahoraviaje(pageable).getContent();
    }

    @GetMapping("/viajes/fecha/{fecha}")
    public List<ViajeDto> findById(@PathVariable LocalDate fecha, Pageable pageable) {
        return viajeService.findByFechahoraviaje(fecha,pageable).getContent();
    }

    @GetMapping("/viajes/rendicion/{idchofer}/{incluir}")
    public List<ViajeDto> findById(@PathVariable int idchofer, @PathVariable boolean incluir) {
        return viajeService.findViajesRendidos(idchofer,incluir);
    }

    @GetMapping("/viajes/empresa/{id}")
    public List<ViajeDto> findByEmpresa(@PathVariable int id, Pageable pageable) {
        return viajeService.findByEmpresa(id, pageable).getContent();
    }

    @GetMapping("/viajes/cliente/{id}")
    public List<ViajeDto> findById(@PathVariable int id, Pageable pageable) {
        return viajeService.findAllByCliente(id, pageable).getContent();
    }

    @GetMapping("/viajes/{id}")
    public ResponseEntity<ViajeDto> findById(@PathVariable int id){
        return ResponseEntity.ok(viajeService.findById(id));
    }

    @DeleteMapping("/viajes/{id}")
    public ResponseEntity<Void> deleteViajeById(@PathVariable int id){
        viajeService.deleteById(id);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/viajes/chofer/{idchofer}")
    public List<ViajeDto> getViajesByChofer(@PathVariable int idchofer, Pageable pageable) {
        return viajeService.findByChofer(idchofer, pageable).getContent();
    }

    //endpoints usuarios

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

    //endpoints vehiculos
    @GetMapping("/{id}")
    public ResponseEntity<VehiculoDto> getById(@PathVariable int id) {
        VehiculoDto vehiculoDto = vehiculoService.findById(id);
        if (vehiculoDto != null) return ResponseEntity.ok(vehiculoDto);
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/patente/{patente}")
    public ResponseEntity<VehiculoDto> getByPatente(@PathVariable String patente) {
        VehiculoDto vehiculoDto = vehiculoService.findByPatente(patente);
        if (vehiculoDto != null) return ResponseEntity.ok(vehiculoDto);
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
    public ResponseEntity<List<VehiculoDto>> getAll() {
        List<VehiculoDto> vehiculoDto = vehiculoService.findAll();
        return ResponseEntity.ok(vehiculoDto);
    }

    @GetMapping("/tipo")
    public ResponseEntity<List<VehiculoDto>> getByTipo(@RequestParam TiposVehiculo tipo) {
        List<VehiculoDto> vehiculoDto = vehiculoService.findByTipoVehiculo(tipo);
        return ResponseEntity.ok(vehiculoDto);
    }
    
    //endpoints de cliente

    @GetMapping("/cliente/{id}")
    public ResponseEntity<ClienteDto> clienteById(@PathVariable int id){
        return ResponseEntity.ok(clienteService.findById(id));
    }

    //SAVE cliente (falta ver relaciones complejas entre clases para guardar)
    @PostMapping("/cliente")
    public ResponseEntity<Boolean> saveCliente(@RequestBody ClienteDto clienteDto) {
        Boolean result = clienteService.save(clienteDto);
        if (result) {
            return ResponseEntity.ok(true);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(false);
        }
    }

    // DELETE para borrar logicamente un cliente por ID
    @DeleteMapping("/cliente/{id}")
    public ResponseEntity<Boolean> cambiarEstado(@PathVariable int id) {
        Boolean result = clienteService.cambiarEstado(id);
        if (result) {
            return ResponseEntity.ok(true);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(false);
        }
    }

    //endpoints chofer

    @GetMapping("/chofer/{id}")
    public ResponseEntity<ChoferDto> findChoferById(@PathVariable int id){
        return ResponseEntity.ok(choferService.findChoferById(id));
    }

    @PostMapping("/chofer")
    public ResponseEntity<Boolean> saveCliente(@RequestBody ChoferDto choferDto) {
        Boolean result = choferService.save(choferDto);
        if (result) {
            return ResponseEntity.ok(true);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(false);
        }
    }

    //DELETE para borrar logicamente por ID un chofer
    @DeleteMapping("/chofer/{id}")
    public ResponseEntity<Boolean> cambiarEstadoChofer(@PathVariable int id) {
        Boolean result = choferService.cambiarEstado(id);
        if (result) {
            return ResponseEntity.ok(true);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(false);
        }
    }

}
