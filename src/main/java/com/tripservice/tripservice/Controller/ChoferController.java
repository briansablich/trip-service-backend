package com.tripservice.tripservice.Controller;

import com.tripservice.tripservice.Config.Permisos;
import org.springframework.security.access.prepost.PreAuthorize;
import com.tripservice.tripservice.Dto.ChoferDto;
import com.tripservice.tripservice.Service.Chofer.IChoferService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/chofer")
class ChoferController {

    private final IChoferService choferService;

    ChoferController(IChoferService choferService) {
        this.choferService = choferService;
    }

    @PreAuthorize(Permisos.DUENIO_O_ADMIN + " or @permisos.esSuFicha(#id)")
    @GetMapping("/getporid/{id}")
    public ResponseEntity<ChoferDto> findChoferById(@PathVariable int id){
        return ResponseEntity.ok(choferService.findChoferById(id));
    }

    @PreAuthorize(Permisos.DUENIO_O_ADMIN)
    @GetMapping("/getpage")
    public ResponseEntity<Page<ChoferDto>> findPageChofers(@PageableDefault(page = 0, size = 10) Pageable page){
        return ResponseEntity.ok(choferService.findPageChofers(page));
    }

    @PreAuthorize(Permisos.DUENIO_O_ADMIN)
    @GetMapping("/getall")
    public ResponseEntity<List<ChoferDto>> findAllChofers(){
        return ResponseEntity.ok(choferService.findAllChofers());
    }

    @PreAuthorize(Permisos.DUENIO_O_ADMIN)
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
    @PreAuthorize(Permisos.DUENIO_O_ADMIN)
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
