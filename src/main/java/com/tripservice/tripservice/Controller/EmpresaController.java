package com.tripservice.tripservice.Controller;

import com.tripservice.tripservice.Config.Permisos;
import org.springframework.security.access.prepost.PreAuthorize;
import com.tripservice.tripservice.Dto.EmpresaDto;
import com.tripservice.tripservice.Service.Empresa.IEmpresaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;

@RestController
@RequestMapping("/empresa")
public class EmpresaController {

    private final IEmpresaService empresaService;

    EmpresaController(IEmpresaService empresaService) {this.empresaService = empresaService;}

    @PreAuthorize(Permisos.DUENIO_O_ADMIN)
    @GetMapping("/getpage")
    public ResponseEntity<Page<EmpresaDto>> empresaPage(@PageableDefault(page = 0, size = 10) Pageable pageable){
        return ResponseEntity.ok(empresaService.findPage(pageable));
    }

    @PreAuthorize(Permisos.DUENIO_O_ADMIN)
    @GetMapping("/getporid/{idempresa}")
    public ResponseEntity<EmpresaDto> empresaById(@PathVariable Integer idempresa){
        return ResponseEntity.ok(empresaService.findById(idempresa));
    }

    @PreAuthorize(Permisos.DUENIO_O_ADMIN)
    @PostMapping("/guardar")
    public ResponseEntity<Boolean> saveCliente(@RequestBody EmpresaDto empresaDto) {
        Boolean result = empresaService.save(empresaDto);
        if (result) {
            return ResponseEntity.ok(true);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(false);
        }
    }

    @PreAuthorize(Permisos.DUENIO_O_ADMIN)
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
