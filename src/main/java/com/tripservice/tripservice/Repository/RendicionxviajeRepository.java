package com.tripservice.tripservice.Repository;

import com.tripservice.tripservice.Entity.Rendicionxviaje;
import com.tripservice.tripservice.Entity.RendicionxviajeId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface RendicionxviajeRepository extends JpaRepository<Rendicionxviaje, RendicionxviajeId>, JpaSpecificationExecutor<Rendicionxviaje> {

    /** El viaje ya está rendido para el chofer en una rendición vigente (D38). */
    boolean existsByViajeIdAndChoferIdAndVigenteTrue(Long viaje, Integer chofer);
}