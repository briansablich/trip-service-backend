package com.tripservice.tripservice.Controller;

import com.tripservice.tripservice.Dto.ViajeDto;
import com.tripservice.tripservice.Service.Viaje.IViajeService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/viaje")
class ViajeController {

    private final IViajeService viajeService;

    ViajeController(IViajeService viajeService) {
        this.viajeService = viajeService;
    }

    @GetMapping("/findall")
    public ResponseEntity<List<ViajeDto>> findAll(){
        return ResponseEntity.ok(viajeService.findAll());
    }

    @GetMapping(value = "/findpage", params = {"page", "size"})
    public List<ViajeDto> getViajes(Pageable pageable) {
        return viajeService.findPageOrderByFechahoraviaje(pageable).getContent();
    }

    @GetMapping("/getentrefecha/{fecha}")
    public List<ViajeDto> findById(@PathVariable LocalDate fecha, Pageable pageable) {
        return viajeService.findByFechahoraviaje(fecha,pageable).getContent();
    }

    @GetMapping("/getallrendicionporchofer/{idchofer}/{incluir}")
    public List<ViajeDto> findById(@PathVariable int idchofer, @PathVariable boolean incluir) {
        return viajeService.findViajesRendidos(idchofer,incluir);
    }

    @GetMapping("/getpageporidempresa/{id}")
    public List<ViajeDto> findByEmpresa(@PathVariable int id, Pageable pageable) {
        return viajeService.findByEmpresa(id, pageable).getContent();
    }

    @GetMapping("/getpageporidcliente/{id}")
    public List<ViajeDto> findById(@PathVariable int id, Pageable pageable) {
        return viajeService.findAllByCliente(id, pageable).getContent();
    }

    @GetMapping("/getporid/{id}")
    public ResponseEntity<ViajeDto> findById(@PathVariable int id){
        return ResponseEntity.ok(viajeService.findById(id));
    }

    @DeleteMapping("/deleteporid/{id}")
    public ResponseEntity<Void> deleteViajeById(@PathVariable int id){
        viajeService.deleteById(id);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/getpageporchofer/{idchofer}")
    public List<ViajeDto> getViajesByChofer(@PathVariable int idchofer, Pageable pageable) {
        return viajeService.findByChofer(idchofer, pageable).getContent();
    }
}
