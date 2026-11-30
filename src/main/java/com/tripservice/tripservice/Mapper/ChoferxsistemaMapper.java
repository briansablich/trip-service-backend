package com.tripservice.tripservice.Mapper;

import com.tripservice.tripservice.Dto.ChoferxsistemaDto;
import com.tripservice.tripservice.Entity.Choferxsistema;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface ChoferxsistemaMapper {
    Choferxsistema toEntity(ChoferxsistemaDto choferxsistemaDto);

    ChoferxsistemaDto toDto(Choferxsistema choferxsistema);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Choferxsistema partialUpdate(ChoferxsistemaDto choferxsistemaDto, @MappingTarget Choferxsistema choferxsistema);
}