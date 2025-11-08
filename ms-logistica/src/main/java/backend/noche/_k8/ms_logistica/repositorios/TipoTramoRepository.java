package backend.noche._k8.ms_logistica.repositorios;

import backend.noche._k8.ms_logistica.entidades.TipoTramo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TipoTramoRepository extends JpaRepository<TipoTramo, Long> {
    Optional<TipoTramo> findByCodigo(String codigo);
}
