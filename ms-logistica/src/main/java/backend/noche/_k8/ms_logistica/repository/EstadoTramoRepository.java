package backend.noche._k8.ms_logistica.repository;

import backend.noche._k8.ms_logistica.entidades.EstadoTramo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EstadoTramoRepository extends JpaRepository<EstadoTramo, Long> {

    Optional<EstadoTramo> findByCodigo(String codigo);
}
