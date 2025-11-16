package backend.noche._k8.ms_costos.services;

import backend.noche._k8.ms_costos.entidades.TarifaDeposito;
import backend.noche._k8.ms_costos.repository.TarifaDepositoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TarifaDepositoServiceImpl implements TarifaDepositoService {

    @Autowired
    private TarifaDepositoRepository tarifaDepositoRepository;

    @Override
    public List<TarifaDeposito> findAll() {
        return tarifaDepositoRepository.findAll();
    }
}
