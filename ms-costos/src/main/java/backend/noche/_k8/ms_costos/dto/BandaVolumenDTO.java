package backend.noche._k8.ms_costos.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BandaVolumenDTO {

    private Long id;
    private BigDecimal volMinM3;
    private BigDecimal volMaxM3;
    private BigDecimal costoBaseKm;
}
