package backend.noche._k8.ms_logistica.repositorios;

import backend.noche._k8.ms_logistica.entidades.EstadoSolicitud;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EstadoSolicitudRepository extends JpaRepository<EstadoSolicitud, Long> {
    Optional<EstadoSolicitud> findByCodigo(String codigo);
}
