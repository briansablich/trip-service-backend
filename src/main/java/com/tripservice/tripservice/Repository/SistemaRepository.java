package com.tripservice.tripservice.Repository;

import com.tripservice.tripservice.Entity.Sistema;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SistemaRepository extends JpaRepository<Sistema, Short> {
}
