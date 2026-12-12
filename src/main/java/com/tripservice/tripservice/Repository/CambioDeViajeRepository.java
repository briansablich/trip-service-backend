package com.tripservice.tripservice.Repository;

import com.tripservice.tripservice.Entity.CambioDeViaje;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;

public interface CambioDeViajeRepository extends JpaRepository<CambioDeViaje, Long> {

    /** Los campos que tienen algún cambio en el viaje. */
    @Query("SELECT DISTINCT c.campo FROM CambioDeViaje c WHERE c.viaje.id = :viaje")
    List<String> camposDelViaje(Long viaje);

    /** Los cambios de esos campos del viaje, del más nuevo al más viejo. */
    @Query(value = "SELECT c FROM CambioDeViaje c LEFT JOIN FETCH c.autor WHERE c.viaje.id = :viaje AND c.campo IN :campos "
            + "ORDER BY c.fecha DESC, c.id DESC",
            countQuery = "SELECT COUNT(c) FROM CambioDeViaje c WHERE c.viaje.id = :viaje AND c.campo IN :campos")
    Page<CambioDeViaje> findByViajeYCampos(Long viaje, Collection<String> campos, Pageable pageable);
}
