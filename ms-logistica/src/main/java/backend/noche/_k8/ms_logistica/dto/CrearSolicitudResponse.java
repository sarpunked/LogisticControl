package backend.noche._k8.ms_logistica.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CrearSolicitudResponse {

    private Long idSolicitud;
    private BigDecimal costoEstimado;
    private BigDecimal tiempoEstimadoHs;

    private RutaDTO ruta;

    @Data
    public static class RutaDTO {
        private Long idRuta;
        private Integer cantTramos;
    }
}
