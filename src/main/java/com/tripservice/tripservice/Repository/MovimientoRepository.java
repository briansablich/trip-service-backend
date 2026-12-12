package com.tripservice.tripservice.Repository;

import com.tripservice.tripservice.Entity.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    /** Sin rendir, o de una rendición anulada (D38). */
    @Query("""
            SELECT m FROM Movimiento m LEFT JOIN m.rendicion r WHERE m.chofer.id = :idChofer
            AND (r IS NULL OR r.estado = com.tripservice.tripservice.Entity.Rendicionesxchofer.Estado.ANULADA)
            ORDER BY m.fecha, m.id""")
    List<Movimiento> findPendientes(@Param("idChofer") Integer idChofer);
}
