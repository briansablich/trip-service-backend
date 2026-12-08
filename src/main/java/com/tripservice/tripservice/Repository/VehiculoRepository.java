package com.tripservice.tripservice.Repository;

import com.tripservice.tripservice.Entity.TiposVehiculo;
import com.tripservice.tripservice.Entity.Vehiculo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VehiculoRepository extends JpaRepository<Vehiculo, Integer>, JpaSpecificationExecutor<Vehiculo> {

    Vehiculo findByPatente(String patente);

    boolean existsVehiculoByPatente(String patente);

    /** Listado paginado en orden de alta. */
    Page<Vehiculo> findAllByOrderByIdAsc(Pageable pageable);

    List<Vehiculo> findByTipo(TiposVehiculo tipo);
}