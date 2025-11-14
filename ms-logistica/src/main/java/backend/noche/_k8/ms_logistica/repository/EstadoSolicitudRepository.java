package backend.noche._k8.ms_logistica.repository;

import backend.noche._k8.ms_logistica.entidades.EstadoSolicitud;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EstadoSolicitudRepository extends JpaRepository<EstadoSolicitud, Long> {

    Optional<EstadoSolicitud> findByCodigo(String codigo);
}
