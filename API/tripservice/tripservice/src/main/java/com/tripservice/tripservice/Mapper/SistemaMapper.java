package com.tripservice.tripservice.Mapper;

import com.tripservice.tripservice.Dto.SistemaDto;
import com.tripservice.tripservice.Entity.Sistema;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface SistemaMapper {
    Sistema toEntity(SistemaDto sistemaDto);

    SistemaDto toDto(Sistema sistema);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Sistema partialUpdate(SistemaDto sistemaDto, @MappingTarget Sistema sistema);
}