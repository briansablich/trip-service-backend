package com.tripservice.tripservice.Mapper;

import com.tripservice.tripservice.Dto.VehiculoDto;
import com.tripservice.tripservice.Entity.Vehiculo;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING,
        uses = {SistemaMapper.class, TiposVehiculoMapper.class})
public interface VehiculoMapper {

    // La agencia no sale del pedido: la pone Hibernate con la del usuario (D1).
    @Mapping(target = "idsistema", ignore = true)
    @Mapping(target = "agencia", ignore = true)
    @Mapping(source = "tipo", target = "tipo")
    Vehiculo toEntity(VehiculoDto vehiculoDto);

    VehiculoDto toDto(Vehiculo vehiculo);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "idsistema", ignore = true)
    @Mapping(target = "agencia", ignore = true)
    Vehiculo partialUpdate(VehiculoDto vehiculoDto, @MappingTarget Vehiculo vehiculo);
}