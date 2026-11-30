package com.tripservice.tripservice.Mapper;

import com.tripservice.tripservice.Dto.ChoferDto;
import com.tripservice.tripservice.Entity.Chofer;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface ChoferMapper {
    Chofer toEntity(ChoferDto choferDto);

    ChoferDto toDto(Chofer chofer);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Chofer partialUpdate(ChoferDto choferDto, @MappingTarget Chofer chofer);
}