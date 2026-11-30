package com.tripservice.tripservice.Mapper;

import com.tripservice.tripservice.Dto.ImagenxvehiculoDto;
import com.tripservice.tripservice.Entity.Imagenxvehiculo;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface ImagenxvehiculoMapper {
    Imagenxvehiculo toEntity(ImagenxvehiculoDto imagenxvehiculoDto);

    ImagenxvehiculoDto toDto(Imagenxvehiculo imagenxvehiculo);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Imagenxvehiculo partialUpdate(ImagenxvehiculoDto imagenxvehiculoDto, @MappingTarget Imagenxvehiculo imagenxvehiculo);
}