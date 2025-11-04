package backend.noche._k8.ms_costos.entidades;

import java.io.Serializable;
import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Table(name = "BANDA_VOLUMEN")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BandaVolumen implements Serializable {
    
@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_BANDA_VOLUMEN")
@SequenceGenerator(name = "SEQ_BANDA_VOLUMEN", sequenceName = "SEQ_BANDA_VOLUMEN", allocationSize = 1)
@Column(name = "ID_BANDA")
private Long id;


@Column(name = "VOL_MIN_M3", precision = 12, scale = 3, nullable = false)
private BigDecimal volMinM3;


@Column(name = "VOL_MAX_M3", precision = 12, scale = 3)
private BigDecimal volMaxM3; // null = abierto superior


@Column(name = "COSTO_BASE_KM", precision = 12, scale = 2, nullable = false)
private BigDecimal costoBaseKm;

}