package backend.noche._k8.ms_costos.repositorios;

import backend.noche._k8.ms_costos.entidades.CalculoCosto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CalculoCostoRepository extends JpaRepository<CalculoCosto, Long> {
    List<CalculoCosto> findByIdTramo(Long idTramo);
    List<CalculoCosto> findByIdCamion(Long idCamion);
}
