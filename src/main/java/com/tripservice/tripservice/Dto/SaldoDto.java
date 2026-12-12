package com.tripservice.tripservice.Dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * Saldo de un chofer con la agencia (D8, D36): positivo, la agencia le debe; negativo, él
 * le debe a la agencia. Es la suma de los movimientos de sus viajes sin rendir (los que
 * tienen un dato faltante figuran pero no suman) y de sus movimientos manuales sin rendir
 * (D38).
 */
public record SaldoDto(ChoferResumenDto chofer, BigDecimal saldo, List<MovimientoDto> pendientes,
                       List<MovimientoManualDto> movimientos)
        implements Serializable {
}
