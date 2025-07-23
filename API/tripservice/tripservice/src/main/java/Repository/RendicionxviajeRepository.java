package Repository;

import Entity.Rendicionxviaje;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RendicionxviajeRepository extends JpaRepository<Rendicionxviaje, Long>, JpaSpecificationExecutor<Rendicionxviaje> {
}