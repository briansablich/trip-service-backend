package com.tripservice.tripservice.Repository;

import com.tripservice.tripservice.Entity.Chofer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface ChoferRepository extends JpaRepository<Chofer, Integer>, JpaSpecificationExecutor<Chofer> {
}