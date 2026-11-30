package com.tripservice.tripservice.Repository;

import com.tripservice.tripservice.Entity.Chofer;
import com.tripservice.tripservice.Entity.Rendicionesxchofer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface RendicionesxchoferRepository extends JpaRepository<Rendicionesxchofer, Long>, JpaSpecificationExecutor<Rendicionesxchofer> {
    Page<Rendicionesxchofer>findAllByOrderByFechaHoraActualizacionDesc(Pageable pageable);
    Page<Rendicionesxchofer>findByChofer(Chofer chofer, Pageable pageable);
}