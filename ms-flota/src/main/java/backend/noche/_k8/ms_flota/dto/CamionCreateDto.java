package backend.noche._k8.ms_flota.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CamionCreateDto {
    private String dominio;
    private BigDecimal capacidadPesoKg;
    private BigDecimal capacidadVolumenM3;
    private BigDecimal costoBaseKm;
    private BigDecimal consumoPromLitrosKm;
    private Boolean disponible = true;
    private Long transportistaId;
}
