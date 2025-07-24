package Repository;

import Entity.Imagenxvehiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ImagenxvehiculoRepository extends JpaRepository<Imagenxvehiculo, Long> {
}