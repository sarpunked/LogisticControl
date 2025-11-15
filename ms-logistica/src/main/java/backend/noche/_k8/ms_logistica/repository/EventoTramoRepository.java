package backend.noche._k8.ms_logistica.repository;

import backend.noche._k8.ms_logistica.entidades.EventoTramo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EventoTramoRepository extends JpaRepository<EventoTramo, Long> {

    List<EventoTramo> findByTramoIdOrderByFechaHoraAsc(Long idTramo);
}
