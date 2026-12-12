package com.tripservice.tripservice.Service.Viaje;

import com.tripservice.tripservice.Dto.CambioDeViajeDto;
import com.tripservice.tripservice.Dto.ViajeDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface IViajeService {

    //----------------------ADMIN--------------------
    //visualizacion
    ViajeDto findById(Long id);
    Page<ViajeDto> findByChofer(Integer idChofer, Pageable pageable);
    Page<ViajeDto> findPageOrderByFechahoraviaje(Pageable pageable);
    Page<ViajeDto> findByEntreFechahoraviaje(LocalDate fecha1, LocalDate fecha2, Pageable pageable);
    Page<ViajeDto> findByFechahoraviajeEspecifica(LocalDate fecha1, Pageable pageable);
    Page<ViajeDto> findByEmpresa(Integer idEmpresa, Pageable pageable);
    Page<ViajeDto> findAllByCliente(Integer idCliente, Pageable pageable);

    //manejo calculos
    List<ViajeDto> findViajesRendidos(Integer idChofer, boolean incluir); //en false trae los viajes que faltan rendir

    //editar y grabar
    Boolean save(ViajeDto viajeDto);

    /** Crea un viaje y lo devuelve (D29). */
    ViajeDto crear(ViajeDto viajeDto);

    /** Edita el viaje del id (D29, D39) y lo devuelve. */
    ViajeDto editar(Long id, ViajeDto viajeDto);

    /** El historial de cambios del viaje (D40); el chofer, solo de lo que ve. */
    Page<CambioDeViajeDto> cambios(Long id, Pageable pageable);

    //---------------------HASTA ACA ADMIN--------------------

}
