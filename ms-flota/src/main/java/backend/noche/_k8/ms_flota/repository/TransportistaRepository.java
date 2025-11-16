package backend.noche._k8.ms_flota.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import backend.noche._k8.ms_flota.entities.Transportista;

@Repository
public interface TransportistaRepository extends JpaRepository<Transportista, Long> {
}
