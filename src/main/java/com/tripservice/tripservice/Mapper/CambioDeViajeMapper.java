package com.tripservice.tripservice.Mapper;

import com.tripservice.tripservice.Dto.CambioDeViajeDto;
import com.tripservice.tripservice.Dto.UsuarioResumenDto;
import com.tripservice.tripservice.Entity.CambioDeViaje;
import com.tripservice.tripservice.Entity.Usuario;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface CambioDeViajeMapper {

    CambioDeViajeDto toDto(CambioDeViaje cambio);

    default UsuarioResumenDto autor(Usuario usuario) {
        return usuario == null ? null : new UsuarioResumenDto(usuario.getId(), usuario.getEmail());
    }
}
