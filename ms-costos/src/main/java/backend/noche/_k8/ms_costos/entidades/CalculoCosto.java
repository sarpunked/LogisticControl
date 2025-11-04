package backend.noche._k8.ms_costos.entidades;

import java.io.Serializable;
import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Table(name = "CALCULO_COSTO",
indexes = {
@Index(name = "IX_CALC_COSTO__ID_TRAMO", columnList = "ID_TRAMO"),
@Index(name = "IX_CALC_COSTO__ID_CAMION", columnList = "ID_CAMION"),
@Index(name = "IX_CALC_COSTO__ID_BANDA", columnList = "ID_BANDA")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CalculoCosto implements Serializable {
@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_CALC_COSTO")
@SequenceGenerator(name = "SEQ_CALC_COSTO", sequenceName = "SEQ_CALC_COSTO", allocationSize = 1)
@Column(name = "ID_CALCULO")
private Long id;


// Referencias externas
@Column(name = "ID_TRAMO", nullable = false)
private Long idTramo;


@Column(name = "ID_CAMION")
private Long idCamion;


// Relación interna a banda de volumen
@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "ID_BANDA", nullable = false)
private BandaVolumen banda;


@Column(name = "DIST_KM", precision = 12, scale = 3, nullable = false)
private BigDecimal distKm;


@Column(name = "COSTO_KM", precision = 14, scale = 2)
private BigDecimal costoKm; // costo por km resultante


@Column(name = "CONSUMO_LITROS", precision = 12, scale = 3)
private BigDecimal consumoLitros;


@Column(name = "COSTO_COMBUSTIBLE", precision = 14, scale = 2)
private BigDecimal costoCombustible;


@Column(name = "COSTO_ESTADIA", precision = 14, scale = 2)
private BigDecimal costoEstadia;


@Column(name = "COSTO_TOTAL", precision = 14, scale = 2, nullable = false)
private BigDecimal costoTotal;

}