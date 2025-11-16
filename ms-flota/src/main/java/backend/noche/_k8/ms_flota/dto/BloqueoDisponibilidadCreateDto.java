package backend.noche._k8.ms_flota.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.AssertTrue;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BloqueoDisponibilidadCreateDto {

    @NotNull
    private Long camionId;

    @NotNull
    private Long idTramo;

    private LocalDateTime desde;

    private LocalDateTime hasta;

    @Size(max = 200)
    private String motivo;

    @AssertTrue(message = "La fecha 'hasta' debe ser posterior a 'desde'")
    public boolean isHastaPosteriorADesde() {
        if (hasta == null || desde == null) {
            return true;
        }
        return hasta.isAfter(desde);
    }
}
