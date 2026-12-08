package com.tripservice.tripservice.Repository;

import com.tripservice.tripservice.Entity.Chofer;
import com.tripservice.tripservice.Entity.Cliente;
import com.tripservice.tripservice.Entity.Viaje;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface ViajeRepository extends JpaRepository<Viaje, Long>, JpaSpecificationExecutor<Viaje> {
    Page<Viaje> findByChofer(Chofer chofer, Pageable pageable);
    // Desempate por id: varios viajes pueden tener la misma fecha (V15).
    Page<Viaje> findAllByOrderByFechahoraviajeDescIdDesc(Pageable pageable);
    Page<Viaje> findAllByCliente(Cliente cliente, Pageable pageable);

    @Query("SELECT v FROM Viaje v INNER JOIN Cliente c ON c.id = v.cliente.id WHERE c.empresa.id = :idempresa")
    Page<Viaje> findByEmpresa(int idempresa, Pageable pageable);

    @Query("SELECT v FROM Viaje v WHERE v.fechahoraviaje >= :inicio AND v.fechahoraviaje < :fin")
    Page<Viaje> findByFechahoraviajeBetween(@Param("inicio") Instant inicio, @Param("fin") Instant fin, Pageable pageable);

    // Reemplazan al procedure GetViajesRendidos (A6): son JPQL, así que el filtro de
    // agencia de Hibernate se aplica también acá.
    @Query("""
            SELECT v FROM Viaje v WHERE v.chofer.id = :idChofer
            AND EXISTS (SELECT 1 FROM Rendicionxviaje rv WHERE rv.viajes = v)
            ORDER BY v.id""")
    List<Viaje> findRendidosByChofer(@Param("idChofer") Integer idChofer);

    @Query("""
            SELECT v FROM Viaje v WHERE v.chofer.id = :idChofer
            AND NOT EXISTS (SELECT 1 FROM Rendicionxviaje rv WHERE rv.viajes = v)
            ORDER BY v.id""")
    List<Viaje> findSinRendirByChofer(@Param("idChofer") Integer idChofer);
}