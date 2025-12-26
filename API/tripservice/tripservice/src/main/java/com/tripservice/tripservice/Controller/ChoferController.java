package com.tripservice.tripservice.Controller;

import com.tripservice.tripservice.Dto.ChoferDto;
import com.tripservice.tripservice.Service.Chofer.IChoferService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/chofer")
class ChoferController {

    private final IChoferService choferService;

    ChoferController(IChoferService choferService) {
        this.choferService = choferService;
    }

    @GetMapping("/getporid/{id}")
    public ResponseEntity<ChoferDto> findChoferById(@PathVariable int id){
        return ResponseEntity.ok(choferService.findChoferById(id));
    }

    @GetMapping("/getall")
    public ResponseEntity<Page<ChoferDto>> findAllChofers(@PageableDefault(page = 0, size = 10) Pageable page){
        return ResponseEntity.ok(choferService.findAllChofers(page));
    }

    @PostMapping("/guardar")
    public ResponseEntity<Boolean> saveChofer(@RequestBody ChoferDto choferDto) {
        Boolean result = choferService.save(choferDto);
        if (result) {
            return ResponseEntity.ok(true);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(false);
        }
    }

    //DELETE para borrar logicamente por ID un chofer
    @DeleteMapping("/deleteporid/{id}")
    public ResponseEntity<Boolean> cambiarEstadoChofer(@PathVariable int id) {
        Boolean result = choferService.cambiarEstado(id);
        if (result) {
            return ResponseEntity.ok(true);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(false);
        }
    }
}
