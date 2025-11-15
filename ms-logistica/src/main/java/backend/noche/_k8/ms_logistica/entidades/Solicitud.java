package backend.noche._k8.ms_logistica.entidades;



import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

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
@Table(name = "SOLICITUD")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Solicitud implements Serializable {
@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_SOLICITUD")
@SequenceGenerator(name = "SEQ_SOLICITUD", sequenceName = "SEQ_SOLICITUD", allocationSize = 1)
@Column(name = "ID_SOLICITUD")
private Long id;


@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "ID_CLIENTE", nullable = false)
private Cliente cliente;


@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "ID_CONTENEDOR", nullable = false)
private Contenedor contenedor;


@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "ID_UBICACION_ORIGEN", nullable = false)
private Ubicacion origen;


@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "ID_UBICACION_DESTINO", nullable = false)
private Ubicacion destino;


@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "ID_ESTADO_SOLICITUD", nullable = false)
private EstadoSolicitud estado;


@Column(name = "COSTO_ESTIMADO", precision = 14, scale = 2)
private BigDecimal costoEstimado;


@Column(name = "TIEMPO_ESTIMADO_HS", precision = 10, scale = 2)
private BigDecimal tiempoEstimadoHs;


@Column(name = "COSTO_FINAL", precision = 14, scale = 2)
private BigDecimal costoFinal;


@Column(name = "TIEMPO_REAL_HS", precision = 10, scale = 2)
private BigDecimal tiempoRealHs;


@CreationTimestamp
@Column(name = "FC_CREACION", nullable = false, updatable = false)
private LocalDateTime fechaCreacion;
}