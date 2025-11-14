package backend.noche._k8.ms_logistica.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SolicitudDTO {

    private Long idSolicitud;
    private String estado;
    private BigDecimal costoEstimado;
    private BigDecimal tiempoEstimadoHs;
}
