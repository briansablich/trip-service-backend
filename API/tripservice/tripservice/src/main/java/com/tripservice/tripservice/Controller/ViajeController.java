package com.tripservice.tripservice.Controller;

import com.tripservice.tripservice.Dto.ChoferDto;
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

    @GetMapping("/getentrefecha/{fecha1}/{fecha2}")
    public List<ViajeDto> findById(@PathVariable LocalDate fecha1, @PathVariable LocalDate fecha2, Pageable pageable) {
        return viajeService.findByEntreFechahoraviaje(fecha1, fecha2, pageable).getContent();
    }

    @GetMapping("/getenfecha/{fecha1}")
    public List<ViajeDto> findById(@PathVariable LocalDate fecha1, Pageable pageable) {
        return viajeService.findByFechahoraviajeEspecifica(fecha1, pageable).getContent();
    }

    //llama a la funcion 'GetViajesRendidos': el boolean es para incluir o no los vaijes ya rendidos
    @GetMapping("/getallrendicionporchofer/{idchofer}/{incluir}")
    public List<ViajeDto> findById(@PathVariable Integer idchofer, @PathVariable boolean incluir) {
        return viajeService.findViajesRendidos(idchofer,incluir);
    }

    @GetMapping("/getpageporidempresa/{id}")
    public List<ViajeDto> findByEmpresa(@PathVariable Integer id, Pageable pageable) {
        return viajeService.findByEmpresa(id, pageable).getContent();
    }

    @GetMapping("/getpageporidcliente/{id}")
    public List<ViajeDto> findById(@PathVariable Integer id, Pageable pageable) {
        return viajeService.findAllByCliente(id, pageable).getContent();
    }

    @GetMapping("/getporid/{id}")
    public ResponseEntity<ViajeDto> findById(@PathVariable Long id){
        return ResponseEntity.ok(viajeService.findById(id));
    }

    @DeleteMapping("/deleteporid/{id}")
    public ResponseEntity<Void> deleteViajeById(@PathVariable Long id){
        viajeService.deleteById(id);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/getpageporchofer/{idchofer}")
    public List<ViajeDto> getViajesByChofer(@PathVariable Integer idchofer, Pageable pageable) {
        return viajeService.findByChofer(idchofer, pageable).getContent();
    }

    //guardar viaje
    @PostMapping("/guardar")
    public ResponseEntity<Boolean> saveViaje(@RequestBody ViajeDto viajeDto){
        Boolean result = viajeService.save(viajeDto);
            if (result) {
            return ResponseEntity.ok(true);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(false);
        }

    }
}
