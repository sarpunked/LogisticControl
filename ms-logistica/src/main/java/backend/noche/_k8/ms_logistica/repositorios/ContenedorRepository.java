package backend.noche._k8.ms_logistica.repositorios;

import backend.noche._k8.ms_logistica.entidades.Contenedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ContenedorRepository extends JpaRepository<Contenedor, Long> {
}
