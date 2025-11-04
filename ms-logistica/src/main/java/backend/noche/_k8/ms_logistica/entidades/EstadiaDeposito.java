package backend.noche._k8.ms_logistica.entidades;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
@Table(name = "ESTADIA_DEPOSITO")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EstadiaDeposito implements Serializable {
@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ESTADIA_DEP")
@SequenceGenerator(name = "SEQ_ESTADIA_DEP", sequenceName = "SEQ_ESTADIA_DEP", allocationSize = 1)
@Column(name = "ID_ESTADIA")
private Long id;


@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "ID_DEPOSITO", nullable = false)
private Deposito deposito;


@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "ID_TRAMO", nullable = false)
private Tramo tramo;


@Column(name = "FC_ENTRADA_REAL")
private LocalDateTime fcEntradaReal;


@Column(name = "FC_SALIDA_REAL")
private LocalDateTime fcSalidaReal;


@Column(name = "DIAS_CALCULADOS", precision = 8, scale = 2)
private BigDecimal diasCalculados;


@Column(name = "COSTO_TOTAL", precision = 14, scale = 2)
private BigDecimal costoTotal;

}