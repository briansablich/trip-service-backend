package com.tripservice.tripservice.Repository;

import com.tripservice.tripservice.Entity.Rendicionxviaje;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface RendicionxviajeRepository extends JpaRepository<Rendicionxviaje, Long>, JpaSpecificationExecutor<Rendicionxviaje> {
}