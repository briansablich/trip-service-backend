package com.tripservice.tripservice.Controller;

import com.tripservice.tripservice.Config.Permisos;
import org.springframework.security.access.prepost.PreAuthorize;
import com.tripservice.tripservice.Dto.ClienteDto;
import com.tripservice.tripservice.Service.Cliente.IClienteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cliente")
class ClienteController {

    private final IClienteService clienteService;

    ClienteController(IClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @PreAuthorize(Permisos.DUENIO_O_ADMIN)
    @GetMapping("/getporid/{idcliente}")
    public ResponseEntity<ClienteDto> clienteById(@PathVariable Integer idcliente){
        return ResponseEntity.ok(clienteService.findById(idcliente));
    }

    @PreAuthorize(Permisos.DUENIO_O_ADMIN)
    @GetMapping("/getporempresa/{idempresa}")
    public ResponseEntity<List<ClienteDto>> clienteByEmpresa(@PathVariable Integer idempresa){
        return ResponseEntity.ok(clienteService.findAllByEmpresa(idempresa));
    }

    //SAVE cliente (falta ver relaciones complejas entre clases para guardar)
    @PreAuthorize(Permisos.DUENIO_O_ADMIN)
    @PostMapping("/guardar")
    public ResponseEntity<Boolean> saveCliente(@RequestBody ClienteDto clienteDto) {
        Boolean result = clienteService.save(clienteDto);
        if (result) {
            return ResponseEntity.ok(true);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(false);
        }
    }

    // DELETE para borrar logicamente un cliente por ID
    @PreAuthorize(Permisos.DUENIO_O_ADMIN)
    @DeleteMapping("/deleteporid/{id}")
    public ResponseEntity<Boolean> cambiarEstado(@PathVariable int id) {
        Boolean result = clienteService.cambiarEstado(id);
        if (result) {
            return ResponseEntity.ok(true);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(false);
        }
    }
}
