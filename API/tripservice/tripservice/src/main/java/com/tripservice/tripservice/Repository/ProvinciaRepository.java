package com.tripservice.tripservice.Repository;

import com.tripservice.tripservice.Entity.Provincia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProvinciaRepository extends JpaRepository<Provincia, Short> {
}