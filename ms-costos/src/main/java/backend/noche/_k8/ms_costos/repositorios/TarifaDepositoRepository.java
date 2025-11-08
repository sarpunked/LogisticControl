package backend.noche._k8.ms_costos.repositorios;

import backend.noche._k8.ms_costos.entidades.TarifaDeposito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TarifaDepositoRepository extends JpaRepository<TarifaDeposito, Long> {
    List<TarifaDeposito> findByIdDeposito(Long idDeposito);
}
