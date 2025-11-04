package backend.noche._k8.ms_costos.entidades;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Table(name = "TARIFA_DEPOSITO",
indexes = {
@Index(name = "IX_TARIFA_DEP__ID_DEP", columnList = "ID_DEPOSITO"),
@Index(name = "IX_TARIFA_DEP__VIG", columnList = "VIGENCIA_DESDE,VIGENCIA_HASTA")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TarifaDeposito implements Serializable {
@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_TARIFA_DEP")
@SequenceGenerator(name = "SEQ_TARIFA_DEP", sequenceName = "SEQ_TARIFA_DEP", allocationSize = 1)
@Column(name = "ID_TARIFA_DEP")
private Long id;


// Referencia externa a DEPOSITO (microservicio Logística)
@Column(name = "ID_DEPOSITO", nullable = false)
private Long idDeposito;


@Column(name = "COSTO_DIARIO", precision = 12, scale = 2, nullable = false)
private BigDecimal costoDiario;


@Column(name = "VIGENCIA_DESDE", nullable = false)
private LocalDate vigenciaDesde;


@Column(name = "VIGENCIA_HASTA")
private LocalDate vigenciaHasta; // puede ser null

}