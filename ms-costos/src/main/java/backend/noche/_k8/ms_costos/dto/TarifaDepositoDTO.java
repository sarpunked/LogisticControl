package backend.noche._k8.ms_costos.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class TarifaDepositoDTO {
    private Long id;
    private Long idDeposito;
    private BigDecimal costoDiario;
    private LocalDate vigenciaDesde;

    // Puede ser null si la tarifa sigue vigente
    private LocalDate vigenciaHasta;
}
