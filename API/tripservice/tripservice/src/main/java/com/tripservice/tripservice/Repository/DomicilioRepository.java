package com.tripservice.tripservice.Repository;

import com.tripservice.tripservice.Entity.Domicilio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DomicilioRepository extends JpaRepository<Domicilio, Long>, JpaSpecificationExecutor<Domicilio> {
    Optional<Domicilio> findByDireccionAndLocalidadAndProvinciaId(String direccion, String localidad, short provinciaId);}