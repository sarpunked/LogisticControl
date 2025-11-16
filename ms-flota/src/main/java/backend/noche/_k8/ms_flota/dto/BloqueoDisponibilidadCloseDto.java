package backend.noche._k8.ms_flota.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.AssertTrue;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BloqueoDisponibilidadCloseDto {

    @NotNull
    private LocalDateTime hasta;

    @AssertTrue(message = "La fecha 'hasta' debe ser posterior al momento actual")
    public boolean isHastaPosteriorAhora() {
        return hasta == null || hasta.isAfter(LocalDateTime.now().minusSeconds(1));
    }
}
