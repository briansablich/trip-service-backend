package com.tripservice.tripservice.Mapper;

import com.tripservice.tripservice.Dto.RendicionesxchoferDto;
import com.tripservice.tripservice.Entity.Rendicionesxchofer;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface RendicionesxchoferMapper {
    Rendicionesxchofer toEntity(RendicionesxchoferDto rendicionesxchoferDto);

    RendicionesxchoferDto toDto(Rendicionesxchofer rendicionesxchofer);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Rendicionesxchofer partialUpdate(RendicionesxchoferDto rendicionesxchoferDto, @MappingTarget Rendicionesxchofer rendicionesxchofer);
}