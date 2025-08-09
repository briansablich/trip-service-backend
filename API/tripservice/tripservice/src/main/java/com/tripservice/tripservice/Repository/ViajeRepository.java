package com.tripservice.tripservice.Repository;

import com.tripservice.tripservice.Entity.Chofer;
import com.tripservice.tripservice.Entity.Viaje;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface ViajeRepository extends JpaRepository<Viaje, Long>, JpaSpecificationExecutor<Viaje> {
    Page<Viaje> findByChofer(Chofer chofer, Pageable pageable);
    Page<Viaje> findAllByOrderByFechahoraviajeDesc(Pageable pageable);

}