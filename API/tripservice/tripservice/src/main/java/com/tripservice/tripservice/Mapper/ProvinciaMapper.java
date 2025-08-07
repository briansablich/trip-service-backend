package com.tripservice.tripservice.Mapper;

import com.tripservice.tripservice.Dto.ProvinciaDto;
import com.tripservice.tripservice.Entity.Provincia;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface ProvinciaMapper {
    Provincia toEntity(ProvinciaDto provinciaDto);

    ProvinciaDto toDto(Provincia provincia);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Provincia partialUpdate(ProvinciaDto provinciaDto, @MappingTarget Provincia provincia);
}