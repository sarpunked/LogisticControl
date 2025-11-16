package backend.noche._k8.ms_flota.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BloqueoDisponibilidadDto {
    private Long id;
    private Long camionId;
    private String dominioCamion;
    private Long idTramo;
    private LocalDateTime desde;
    private LocalDateTime hasta;
    private String motivo;
}
