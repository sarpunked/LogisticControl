package backend.noche._k8.ms_flota.repositorios;

import backend.noche._k8.ms_flota.entidades.BloqueoDisponibilidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BloqueoDisponibilidadRepository extends JpaRepository<BloqueoDisponibilidad, Long> {
    List<BloqueoDisponibilidad> findByIdTramo(Long idTramo);
}
