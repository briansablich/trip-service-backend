package com.tripservice.tripservice.Mapper;

import com.tripservice.tripservice.Dto.PersonaDto;
import com.tripservice.tripservice.Entity.Persona;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface PersonaMapper {
    Persona toEntity(PersonaDto personaDto);

    PersonaDto toDto(Persona persona);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Persona partialUpdate(PersonaDto personaDto, @MappingTarget Persona persona);
}