package com.tripservice.tripservice.Controller;

import com.tripservice.tripservice.Dto.ClienteDto;
import com.tripservice.tripservice.Dto.EmpresaDto;
import com.tripservice.tripservice.Service.Empresa.IEmpresaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/empresa")
public class EmpresaController {

    private final IEmpresaService empresaService;

    EmpresaController(IEmpresaService empresaService) {this.empresaService = empresaService;}

    @GetMapping("/getall")
    public ResponseEntity<List<EmpresaDto>> empresaAll(){
        return ResponseEntity.ok(empresaService.findAll());
    }

    @GetMapping("/getporid/{idempresa}")
    public ResponseEntity<EmpresaDto> empresaById(@PathVariable Integer idempresa){
        return ResponseEntity.ok(empresaService.findById(idempresa));
    }

    @PostMapping("/guardar")
    public ResponseEntity<Boolean> saveCliente(@RequestBody EmpresaDto empresaDto) {
        Boolean result = empresaService.save(empresaDto);
        if (result) {
            return ResponseEntity.ok(true);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(false);
        }
    }

    @DeleteMapping("/deleteporid/{id}")
    public ResponseEntity<Boolean> cambiarEstado(@PathVariable Integer id) {
        Boolean result = empresaService.cambiarEstado(id);
        if (result) {
            return ResponseEntity.ok(true);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(false);
        }
    }
}
