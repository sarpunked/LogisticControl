package backend.noche._k8.ms_costos.services;

import backend.noche._k8.ms_costos.entidades.TarifaDeposito;

import java.util.List;

public interface TarifaDepositoService {
    List<TarifaDeposito> findAll();
}
