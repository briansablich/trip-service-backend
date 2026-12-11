package com.tripservice.tripservice.Repository;

import com.tripservice.tripservice.Entity.Sesion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface SesionRepository extends JpaRepository<Sesion, Long> {

    Optional<Sesion> findByHashToken(String hashToken);

    @Modifying
    @Query("UPDATE Sesion s SET s.anulacion = :ahora WHERE s.usuario.id = :idUsuario AND s.anulacion IS NULL")
    int anularTodas(@Param("idUsuario") Integer idUsuario, @Param("ahora") Instant ahora);

    /** Cierra las sesiones abiertas en una agencia, al dar de baja la membresía. */
    @Modifying
    @Query("UPDATE Sesion s SET s.anulacion = :ahora WHERE s.membresia.id = :idMembresia AND s.anulacion IS NULL")
    int anularDeLaMembresia(@Param("idMembresia") Integer idMembresia, @Param("ahora") Instant ahora);
}
