package com.tripservice.tripservice.Repository;

import com.tripservice.tripservice.Entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer>, JpaSpecificationExecutor<Usuario> {

    /** El email es único global (V3), así que hay a lo sumo uno. */
    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByChofer_Id(Integer idChofer);
}
