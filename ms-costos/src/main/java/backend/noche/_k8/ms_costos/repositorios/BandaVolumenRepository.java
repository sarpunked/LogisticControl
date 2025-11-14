package backend.noche._k8.ms_costos.repositorios;

import backend.noche._k8.ms_costos.entidades.BandaVolumen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BandaVolumenRepository extends JpaRepository<BandaVolumen, Long> {
}
