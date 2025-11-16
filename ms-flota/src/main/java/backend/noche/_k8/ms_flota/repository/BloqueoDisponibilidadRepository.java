package backend.noche._k8.ms_flota.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import backend.noche._k8.ms_flota.entities.BloqueoDisponibilidad;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BloqueoDisponibilidadRepository extends JpaRepository<BloqueoDisponibilidad, Long> {
    List<BloqueoDisponibilidad> findByIdTramo(Long idTramo);

    List<BloqueoDisponibilidad> findByHastaIsNull();

    boolean existsByCamion_IdAndHastaIsNull(Long camionId);

    Optional<BloqueoDisponibilidad> findFirstByCamion_IdAndHastaIsNull(Long camionId);

    boolean existsByCamion_IdAndDesdeLessThanEqualAndHastaGreaterThanEqual(Long camionId, LocalDateTime desde, LocalDateTime hasta);
}
