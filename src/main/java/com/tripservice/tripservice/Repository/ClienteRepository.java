package com.tripservice.tripservice.Repository;

import com.tripservice.tripservice.Entity.Cliente;
import com.tripservice.tripservice.Entity.Empresa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Integer>, JpaSpecificationExecutor<Cliente> {
    List<Cliente> findAllByEmpresa (Empresa empresa);
}