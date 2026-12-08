package com.tripservice.tripservice.Repository;

import com.tripservice.tripservice.Entity.Chofer;
import com.tripservice.tripservice.Entity.Rendicionesxchofer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RendicionesxchoferRepository extends JpaRepository<Rendicionesxchofer, Long>, JpaSpecificationExecutor<Rendicionesxchofer> {
    // Más recientes primero, con desempate por id (P7).
    Page<Rendicionesxchofer> findAllByOrderByFechaHoraActualizacionDescIdDesc(Pageable pageable);
    Page<Rendicionesxchofer> findByChoferOrderByFechaHoraActualizacionDescIdDesc(Chofer chofer, Pageable pageable);
    List<Rendicionesxchofer> findAllByOrderByFechaHoraActualizacionDescIdDesc();
}