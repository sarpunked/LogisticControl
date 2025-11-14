package backend.noche._k8.ms_logistica.repository;

import backend.noche._k8.ms_logistica.entidades.TipoTramo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TipoTramoRepository extends JpaRepository<TipoTramo, Long> {

    Optional<TipoTramo> findByCodigo(String codigo);
}
