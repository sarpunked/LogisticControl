package backend.noche._k8.ms_flota.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import backend.noche._k8.ms_flota.entities.BloqueoDisponibilidad;

import java.util.List;

@Repository
public interface BloqueoDisponibilidadRepository extends JpaRepository<BloqueoDisponibilidad, Long> {
    List<BloqueoDisponibilidad> findByIdTramo(Long idTramo);
}
