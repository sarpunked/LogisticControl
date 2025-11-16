package backend.noche._k8.ms_flota.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CamionDto {
    private Long id;
    private String dominio;
    private BigDecimal capacidadPesoKg;
    private BigDecimal capacidadVolumenM3;
    private BigDecimal costoBaseKm;
    private BigDecimal consumoPromLitrosKm;
    private Boolean disponible;
    private Long transportistaId;
}