package backend.noche._k8.ms_logistica.repositorios;

import backend.noche._k8.ms_logistica.entidades.Solicitud;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SolicitudRepository extends JpaRepository<Solicitud, Long> {
}
