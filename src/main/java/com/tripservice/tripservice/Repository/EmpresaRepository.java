package com.tripservice.tripservice.Repository;

import com.tripservice.tripservice.Entity.Empresa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface EmpresaRepository extends JpaRepository<Empresa, Integer>, JpaSpecificationExecutor<Empresa> {

    /** Listado paginado en orden de alta. */
    Page<Empresa> findAllByOrderByIdAsc(Pageable pageable);
}