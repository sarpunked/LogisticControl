package backend.noche._k8.ms_logistica.repository;

import backend.noche._k8.ms_logistica.entidades.EstadiaDeposito;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EstadiaDepositoRepository extends JpaRepository<EstadiaDeposito, Long> {

    List<EstadiaDeposito> findByTramoId(Long idTramo);
}
