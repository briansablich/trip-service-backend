package Repository;

import Entity.TiposVehiculo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TiposVehiculoRepository extends JpaRepository<TiposVehiculo, Short> {
}