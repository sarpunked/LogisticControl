package backend.noche._k8.ms_logistica.repository;

import backend.noche._k8.ms_logistica.entidades.Solicitud;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SolicitudRepository extends JpaRepository<Solicitud, Long> {
}
