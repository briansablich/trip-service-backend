package com.tripservice.tripservice.Service.Viaje;

import com.tripservice.tripservice.Dto.ViajeDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface IViajeService {

    //----------------------ADMIN--------------------
    //visualizacion
    ViajeDto findById(long id);
    Page<ViajeDto> findByChofer(int idChofer, Pageable pageable);
    Page<ViajeDto> findPageOrderByFechahoraviaje(Pageable pageable);
    Page<ViajeDto> findByFechahoraviaje(LocalDate fecha, Pageable pageable);
    Page<ViajeDto> findByEmpresa(int idEmpresa, Pageable pageable);
    Page<ViajeDto> findAllByCliente(int idCliente, Pageable pageable);

    //manejo calculos
    List<ViajeDto> findAll();
    List<ViajeDto> findViajesRendidos(int idChofer, boolean incluir); //en false trae los viajes que faltan rendir

    //editar y grabar
    boolean save(ViajeDto viajeDto);

    //deletear
    boolean deleteById(long id);

    //---------------------HASTA ACA ADMIN--------------------

}
