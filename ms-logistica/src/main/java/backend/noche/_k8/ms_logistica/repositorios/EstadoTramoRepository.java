package backend.noche._k8.ms_logistica.repositorios;

import backend.noche._k8.ms_logistica.entidades.EstadoTramo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EstadoTramoRepository extends JpaRepository<EstadoTramo, Long> {
    Optional<EstadoTramo> findByCodigo(String codigo);
}
