package backend.noche._k8.ms_costos.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CalculoCostoDTO {

    private Long id;

    private Long idTramo;
    private Long idCamion;

    private Long idBanda;

    private BigDecimal distKm;
    private BigDecimal costoKm;
    private BigDecimal consumoLitros;
    private BigDecimal costoCombustible;
    private BigDecimal costoEstadia;
    private BigDecimal costoTotal;
}