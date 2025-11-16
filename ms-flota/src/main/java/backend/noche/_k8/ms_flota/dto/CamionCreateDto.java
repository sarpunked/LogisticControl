package backend.noche._k8.ms_flota.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import javax.validation.constraints.NotNull;
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CamionCreateDto {
    private String dominio;
    @NotNull
    private BigDecimal capacidadPesoKg;
    @NotNull
    private BigDecimal capacidadVolumenM3;
    @NotNull
    private BigDecimal costoBaseKm;
    @NotNull
    private BigDecimal consumoPromLitrosKm;
    private Boolean disponible = true;
    private Long transportistaId;
}
