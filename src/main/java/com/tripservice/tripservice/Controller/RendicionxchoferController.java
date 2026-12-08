package com.tripservice.tripservice.Controller;

import com.tripservice.tripservice.Config.Permisos;
import org.springframework.security.access.prepost.PreAuthorize;
import com.tripservice.tripservice.Dto.RendicionesxchoferDto;
import com.tripservice.tripservice.Service.Rendicion.IRendicionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rendicionxchofer")
public class RendicionxchoferController {

    private final IRendicionService rendicionService;

    public RendicionxchoferController(IRendicionService rendicionService) {
        this.rendicionService = rendicionService;
    }

    @PreAuthorize(Permisos.DUENIO_O_ADMIN)
    @GetMapping("/getall")
    public ResponseEntity<List<RendicionesxchoferDto>> rendicionxchoferAll(){
        return ResponseEntity.ok(rendicionService.findAll());
    }

    @PreAuthorize(Permisos.CUALQUIER_ROL)
    @GetMapping("/getporid/{idrendicion}")
    public ResponseEntity<RendicionesxchoferDto> empresaById(@PathVariable Long idrendicion){
        return ResponseEntity.ok(rendicionService.findById(idrendicion));
    }

    @PreAuthorize(Permisos.DUENIO)
    @PostMapping("/guardar")
    public ResponseEntity<Boolean> save(@RequestBody RendicionesxchoferDto rendicionesxchoferDto) {
        Boolean result = rendicionService.save(rendicionesxchoferDto);
        if (result) {
            return ResponseEntity.ok(true);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(false);
        }
    }

    @PreAuthorize(Permisos.DUENIO_O_ADMIN)
    @GetMapping("/findpage")
    public ResponseEntity<Page<RendicionesxchoferDto>> getRendicionxchofer(@PageableDefault(page = 0, size = 10) Pageable pageable) {
        return ResponseEntity.ok(rendicionService.findPage(pageable));
    }

    @PreAuthorize(Permisos.DUENIO_O_ADMIN + " or @permisos.esSuFicha(#id)")
    @GetMapping("/getpagexchofer/{id}")
    public ResponseEntity<Page<RendicionesxchoferDto>> findById(@PathVariable Integer id, Pageable pageable) {
        return ResponseEntity.ok(rendicionService.findByChoferId(id, pageable));
    }

}
