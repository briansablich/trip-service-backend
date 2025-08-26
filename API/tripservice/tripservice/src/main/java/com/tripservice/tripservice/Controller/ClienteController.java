package com.tripservice.tripservice.Controller;

import com.tripservice.tripservice.Dto.ClienteDto;
import com.tripservice.tripservice.Service.Cliente.IClienteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cliente")
class ClienteController {

    private final IClienteService clienteService;

    ClienteController(IClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping("/getporid/{id}")
    public ResponseEntity<ClienteDto> clienteById(@PathVariable int id){
        return ResponseEntity.ok(clienteService.findById(id));
    }

    //SAVE cliente (falta ver relaciones complejas entre clases para guardar)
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
