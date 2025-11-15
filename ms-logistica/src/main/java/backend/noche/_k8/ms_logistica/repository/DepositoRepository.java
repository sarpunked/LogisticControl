package backend.noche._k8.ms_logistica.repository;

import backend.noche._k8.ms_logistica.entidades.Deposito;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepositoRepository extends JpaRepository<Deposito, Long> {
}
