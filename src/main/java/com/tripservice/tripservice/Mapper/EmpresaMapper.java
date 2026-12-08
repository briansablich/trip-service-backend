package com.tripservice.tripservice.Mapper;

import com.tripservice.tripservice.Dto.EmpresaDto;
import com.tripservice.tripservice.Entity.Empresa;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface EmpresaMapper {
    // La agencia no sale del pedido: la pone Hibernate con la del usuario (D1).
    @Mapping(target = "idsistema", ignore = true)
    @Mapping(target = "agencia", ignore = true)
    Empresa toEntity(EmpresaDto empresaDto);

    EmpresaDto toDto(Empresa empresa);

    // La agencia no sale del pedido: la pone Hibernate con la del usuario (D1).
    @Mapping(target = "idsistema", ignore = true)
    @Mapping(target = "agencia", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Empresa partialUpdate(EmpresaDto empresaDto, @MappingTarget Empresa empresa);
}