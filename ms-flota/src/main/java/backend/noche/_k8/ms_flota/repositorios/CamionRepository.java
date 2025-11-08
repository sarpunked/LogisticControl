package backend.noche._k8.ms_flota.repositorios;

import backend.noche._k8.ms_flota.entidades.Camion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CamionRepository extends JpaRepository<Camion, Long> {
    Optional<Camion> findByDominio(String dominio);
    List<Camion> findByDisponible(Boolean disponible);
}
