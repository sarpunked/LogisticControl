package backend.noche._k8.ms_logistica.repository;

import backend.noche._k8.ms_logistica.entidades.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
}
