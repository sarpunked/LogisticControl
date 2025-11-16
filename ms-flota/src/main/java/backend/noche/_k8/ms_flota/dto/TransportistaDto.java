package backend.noche._k8.ms_flota.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransportistaDto {
    private Long id;
    private String nombre;
    private String telefono;
}
