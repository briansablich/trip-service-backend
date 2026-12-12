package com.tripservice.tripservice.Service.Rendicion;

import com.tripservice.tripservice.Dto.CambioDeEstadoDeRendicionDto;
import com.tripservice.tripservice.Dto.MovimientoManualDto;
import com.tripservice.tripservice.Dto.MovimientoNuevoDto;
import com.tripservice.tripservice.Dto.RendicionNuevaDto;
import com.tripservice.tripservice.Dto.RendicionesxchoferDto;
import com.tripservice.tripservice.Dto.SaldoDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IRendicionService {

    /** Crea la rendición de un chofer con el total que calcula el sistema (D36). */
    RendicionesxchoferDto crear(RendicionNuevaDto pedido);

    /** Anula una rendición: sus viajes y movimientos vuelven a quedar pendientes (D38). */
    RendicionesxchoferDto cambiarEstado(Long id, CambioDeEstadoDeRendicionDto cambio);

    /** Carga un movimiento manual en el saldo del chofer (D38). */
    MovimientoManualDto crearMovimiento(Integer idChofer, MovimientoNuevoDto pedido);

    /** Saldo del chofer con sus viajes y movimientos sin rendir (D8, D36, D38). */
    SaldoDto saldo(Integer idChofer);

    RendicionesxchoferDto findById(Long id);

    Page<RendicionesxchoferDto> findPage(Pageable pageable);

    Page<RendicionesxchoferDto> findByChoferId(Integer idChofer, Pageable pageable);
}
