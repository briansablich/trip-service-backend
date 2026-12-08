package com.tripservice.tripservice.Mapper;

import com.tripservice.tripservice.Dto.DomicilioDto;
import com.tripservice.tripservice.Entity.Domicilio;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface DomicilioMapper {
    // La agencia no sale del pedido: la pone Hibernate con la del usuario (D1).
    @Mapping(target = "idsistema", ignore = true)
    @Mapping(target = "agencia", ignore = true)
    Domicilio toEntity(DomicilioDto domicilioDto);

    DomicilioDto toDto(Domicilio domicilio);

    // La agencia no sale del pedido: la pone Hibernate con la del usuario (D1).
    @Mapping(target = "idsistema", ignore = true)
    @Mapping(target = "agencia", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Domicilio partialUpdate(DomicilioDto domicilioDto, @MappingTarget Domicilio domicilio);
}