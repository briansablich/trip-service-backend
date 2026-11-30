package com.tripservice.tripservice.Mapper;

import com.tripservice.tripservice.Dto.RolDto;
import com.tripservice.tripservice.Entity.Rol;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface RolMapper {
    Rol toEntity(RolDto rolDto);

    RolDto toDto(Rol rol);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Rol partialUpdate(RolDto rolDto, @MappingTarget Rol rol);
}