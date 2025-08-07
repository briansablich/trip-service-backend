package com.tripservice.tripservice.Mapper;

import com.tripservice.tripservice.Dto.DomicilioDto;
import com.tripservice.tripservice.Entity.Domicilio;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface DomicilioMapper {
    Domicilio toEntity(DomicilioDto domicilioDto);

    DomicilioDto toDto(Domicilio domicilio);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Domicilio partialUpdate(DomicilioDto domicilioDto, @MappingTarget Domicilio domicilio);
}