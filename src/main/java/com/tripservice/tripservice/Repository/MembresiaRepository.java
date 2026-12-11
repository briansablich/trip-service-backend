package com.tripservice.tripservice.Repository;

import com.tripservice.tripservice.Entity.Membresia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** {@link Membresia} no se filtra por agencia: cada consulta dice de qué agencia o cuenta. */
@Repository
public interface MembresiaRepository extends JpaRepository<Membresia, Integer> {

    /** Las agencias a las que puede entrar la cuenta, en orden de id de agencia. */
    @Query("""
            SELECT m FROM Membresia m JOIN FETCH m.agencia JOIN FETCH m.rol
            WHERE m.usuario.id = :idUsuario AND m.activa = TRUE
            ORDER BY m.agencia.id""")
    List<Membresia> findActivasDeLaCuenta(@Param("idUsuario") Integer idUsuario);

    /** Los miembros de una agencia, activos o no, en orden de alta. */
    @Query("""
            SELECT m FROM Membresia m JOIN FETCH m.usuario JOIN FETCH m.rol
            WHERE m.agencia.id = :idSistema
            ORDER BY m.id""")
    List<Membresia> findDeLaAgencia(@Param("idSistema") Short idSistema);

    Optional<Membresia> findByIdAndAgencia_Id(Integer id, Short idSistema);

    boolean existsByChofer_Id(Integer idChofer);
}
