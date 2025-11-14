package backend.noche._k8.ms_logistica.repository;

import backend.noche._k8.ms_logistica.entidades.Tramo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TramoRepository extends JpaRepository<Tramo, Long> {

    List<Tramo> findByRutaIdOrderByOrdenAsc(Long idRuta);
}
