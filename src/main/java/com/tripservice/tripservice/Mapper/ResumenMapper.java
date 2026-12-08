package com.tripservice.tripservice.Mapper;

import com.tripservice.tripservice.Dto.ChoferResumenDto;
import com.tripservice.tripservice.Dto.ClienteResumenDto;
import com.tripservice.tripservice.Dto.EmpresaResumenDto;
import com.tripservice.tripservice.Entity.Chofer;
import com.tripservice.tripservice.Entity.Cliente;
import com.tripservice.tripservice.Entity.Empresa;
import com.tripservice.tripservice.Entity.Persona;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * Resúmenes de chofer, cliente y empresa que se muestran dentro de otras respuestas (S5).
 * Al recibir solo se toma el {@code id}: el resto de la ficha no se cambia desde un viaje,
 * una rendición o un cliente.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ResumenMapper {

    default ChoferResumenDto resumen(Chofer chofer) {
        if (chofer == null) return null;
        Persona persona = chofer.getPersona();
        return new ChoferResumenDto(chofer.getId(),
                persona == null ? null : persona.getNombres(),
                persona == null ? null : persona.getApellidos());
    }

    default Chofer choferPorId(ChoferResumenDto dto) {
        if (dto == null) return null;
        Chofer chofer = new Chofer();
        chofer.setId(dto.id());
        return chofer;
    }

    default ClienteResumenDto resumen(Cliente cliente) {
        if (cliente == null) return null;
        Persona persona = cliente.getPersona();
        return new ClienteResumenDto(cliente.getId(),
                persona == null ? null : persona.getNombres(),
                persona == null ? null : persona.getApellidos(),
                resumen(cliente.getEmpresa()));
    }

    default Cliente clientePorId(ClienteResumenDto dto) {
        if (dto == null) return null;
        Cliente cliente = new Cliente();
        cliente.setId(dto.id());
        return cliente;
    }

    default EmpresaResumenDto resumen(Empresa empresa) {
        if (empresa == null) return null;
        return new EmpresaResumenDto(empresa.getId(), empresa.getNombre());
    }

    default Empresa empresaPorId(EmpresaResumenDto dto) {
        if (dto == null) return null;
        Empresa empresa = new Empresa();
        empresa.setId(dto.id());
        return empresa;
    }
}
