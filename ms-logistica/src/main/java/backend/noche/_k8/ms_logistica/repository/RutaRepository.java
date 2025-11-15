package backend.noche._k8.ms_logistica.repository;

import backend.noche._k8.ms_logistica.entidades.Ruta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RutaRepository extends JpaRepository<Ruta, Long> {

    Optional<Ruta> findBySolicitudId(Long idSolicitud);
}
