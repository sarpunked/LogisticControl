package backend.noche._k8.ms_flota.repositorios;

import backend.noche._k8.ms_flota.entidades.Transportista;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransportistaRepository extends JpaRepository<Transportista, Long> {
}
