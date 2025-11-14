package backend.noche._k8.ms_logistica.repository;

import backend.noche._k8.ms_logistica.entidades.Ubicacion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UbicacionRepository extends JpaRepository<Ubicacion, Long> {
}
