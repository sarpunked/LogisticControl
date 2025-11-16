package backend.noche._k8.ms_flota.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransportistaUpdateDto {
    @Size(max = 120)
    private String nombre;

    @Size(max = 40)
    private String telefono;
}
