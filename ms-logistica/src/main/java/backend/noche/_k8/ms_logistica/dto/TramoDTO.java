package backend.noche._k8.ms_logistica.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TramoDTO {
    private Long idTramo;
    private Integer orden;
    private BigDecimal distKm;
    private BigDecimal tiempoHs;
}
