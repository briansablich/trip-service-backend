package com.tripservice.tripservice.Repository;

import com.tripservice.tripservice.Entity.Persona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PersonaRepository extends JpaRepository<Persona, Integer>, JpaSpecificationExecutor<Persona> {

    /**
     * Personas con ese DNI que ya son chofer o cliente de la agencia del usuario (A3).
     * {@code PERSONAS} no tiene agencia: el filtro de {@code @TenantId} se aplica en las
     * subconsultas sobre {@code Chofer} y {@code Cliente}.
     */
    @Query("""
            SELECT p FROM Persona p
            WHERE p.dni = :dni
              AND (EXISTS (SELECT 1 FROM Chofer c WHERE c.persona = p)
                   OR EXISTS (SELECT 1 FROM Cliente c WHERE c.persona = p))
            ORDER BY p.id""")
    List<Persona> findDeLaAgenciaPorDni(@Param("dni") String dni);
}
