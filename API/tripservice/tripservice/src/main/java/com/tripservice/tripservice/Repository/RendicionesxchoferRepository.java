package Repository;

import Entity.Rendicionesxchofer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface RendicionesxchoferRepository extends JpaRepository<Rendicionesxchofer, Long>, JpaSpecificationExecutor<Rendicionesxchofer> {
}