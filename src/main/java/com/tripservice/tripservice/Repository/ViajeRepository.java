package com.tripservice.tripservice.Repository;

import com.tripservice.tripservice.Entity.Cliente;
import com.tripservice.tripservice.Entity.Viaje;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ViajeRepository extends JpaRepository<Viaje, Long>, JpaSpecificationExecutor<Viaje> {
    /** Los viajes en que el chofer tiene algún tramo (D34). */
    @Query("""
            SELECT v FROM Viaje v WHERE EXISTS
            (SELECT 1 FROM Tramo t WHERE t.viaje = v AND t.chofer.id = :idChofer)""")
    Page<Viaje> findByChofer(@Param("idChofer") Integer idChofer, Pageable pageable);
    // Desempate por id: varios viajes pueden tener la misma fecha y hora (V15).
    Page<Viaje> findAllByOrderByFechaDescHoraBusquedaDescIdDesc(Pageable pageable);
    Page<Viaje> findAllByCliente(Cliente cliente, Pageable pageable);

    /** Los viajes que paga la empresa (V9); antes se deducía de la empresa del pasajero. */
    @Query("SELECT v FROM Viaje v WHERE v.empresaPagadora.id = :idempresa")
    Page<Viaje> findByEmpresa(@Param("idempresa") int idempresa, Pageable pageable);

    /** Días en horario de Argentina, ambos incluidos (D31). */
    @Query("SELECT v FROM Viaje v WHERE v.fecha BETWEEN :desde AND :hasta")
    Page<Viaje> findByFechaEntre(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta, Pageable pageable);

    // Reemplazan al procedure GetViajesRendidos (A6): son JPQL, así que el filtro de
    // agencia de Hibernate se aplica también acá.
    @Query("""
            SELECT v FROM Viaje v WHERE EXISTS
            (SELECT 1 FROM Tramo t WHERE t.viaje = v AND t.chofer.id = :idChofer)
            AND EXISTS (SELECT 1 FROM Rendicionxviaje rv WHERE rv.viajes = v)
            ORDER BY v.id""")
    List<Viaje> findRendidosByChofer(@Param("idChofer") Integer idChofer);

    @Query("""
            SELECT v FROM Viaje v WHERE EXISTS
            (SELECT 1 FROM Tramo t WHERE t.viaje = v AND t.chofer.id = :idChofer)
            AND NOT EXISTS (SELECT 1 FROM Rendicionxviaje rv WHERE rv.viajes = v)
            ORDER BY v.id""")
    List<Viaje> findSinRendirByChofer(@Param("idChofer") Integer idChofer);
}