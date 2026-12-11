package com.tripservice.tripservice.Service.Usuario;

import com.tripservice.tripservice.Dto.CambioDeEstadoDto;
import com.tripservice.tripservice.Dto.CambioDeRolDto;
import com.tripservice.tripservice.Dto.MiembroDto;

import java.util.List;

/** Usuarios y roles de una agencia (A17). Solo el dueño (D11). */
public interface IMiembroService {

    List<MiembroDto> listar(Short idSistema);

    /** Da o quita el rol de admin. Se aplica cuando el miembro renueva su token (D28). */
    MiembroDto cambiarRol(Integer idMembresia, CambioDeRolDto cambio, Short idSistema);

    /** Da de baja o reactiva una membresía. La baja cierra sus sesiones en la agencia. */
    MiembroDto cambiarEstado(Integer idMembresia, CambioDeEstadoDto cambio, Short idSistema);
}
