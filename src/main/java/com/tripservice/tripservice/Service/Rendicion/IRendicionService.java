package com.tripservice.tripservice.Service.Rendicion;

import com.tripservice.tripservice.Dto.RendicionNuevaDto;
import com.tripservice.tripservice.Dto.RendicionesxchoferDto;
import com.tripservice.tripservice.Dto.SaldoDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IRendicionService {

    /** Crea la rendición de un chofer con el total que calcula el sistema (D36). */
    RendicionesxchoferDto crear(RendicionNuevaDto pedido);

    /** Saldo del chofer con sus viajes sin rendir (D8, D36). */
    SaldoDto saldo(Integer idChofer);

    RendicionesxchoferDto findById(Long id);

    Page<RendicionesxchoferDto> findPage(Pageable pageable);

    Page<RendicionesxchoferDto> findByChoferId(Integer idChofer, Pageable pageable);
}
