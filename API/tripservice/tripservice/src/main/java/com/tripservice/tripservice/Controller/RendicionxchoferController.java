package com.tripservice.tripservice.Controller;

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

    @GetMapping("/getall")
    public ResponseEntity<List<RendicionesxchoferDto>> rendicionxchoferAll(){
        return ResponseEntity.ok(rendicionService.findAll());
    }

    @GetMapping("/getporid/{idrendicion}")
    public ResponseEntity<RendicionesxchoferDto> empresaById(@PathVariable Long idrendicion){
        return ResponseEntity.ok(rendicionService.findById(idrendicion));
    }

    @PostMapping("/guardar")
    public ResponseEntity<Boolean> saveCliente(@RequestBody RendicionesxchoferDto rendicionesxchoferDto) {
        Boolean result = rendicionService.save(rendicionesxchoferDto);
        if (result) {
            return ResponseEntity.ok(true);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(false);
        }
    }

    @GetMapping("/findpage")
    public ResponseEntity<Page<RendicionesxchoferDto>> getRendicionxchofer(@PageableDefault(page = 0, size = 10) Pageable pageable) {
        return ResponseEntity.ok(rendicionService.findPage(pageable));
    }

    @GetMapping("/getpagexchofer/{id}")
    public ResponseEntity<Page<RendicionesxchoferDto>> findById(@PathVariable Integer id, Pageable pageable) {
        return ResponseEntity.ok(rendicionService.findByChoferId(id, pageable));
    }

}
