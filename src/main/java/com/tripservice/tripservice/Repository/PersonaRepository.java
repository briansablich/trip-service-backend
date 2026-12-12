package com.tripservice.tripservice.Repository;

import com.tripservice.tripservice.Entity.Persona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PersonaRepository extends JpaRepository<Persona, Integer>, JpaSpecificationExecutor<Persona> {

    /** La persona de la agencia del usuario con ese DNI (filtrada por {@code @TenantId}; único por agencia, D30). */
    Optional<Persona> findByDni(String dni);
}
