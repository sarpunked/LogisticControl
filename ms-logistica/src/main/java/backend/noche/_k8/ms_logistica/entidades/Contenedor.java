package backend.noche._k8.ms_logistica.entidades;

import java.io.Serializable;
import java.math.BigDecimal;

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
@Table(name = "CONTENEDOR")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Contenedor implements Serializable {
@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_CONTENEDOR")
@SequenceGenerator(name = "SEQ_CONTENEDOR", sequenceName = "SEQ_CONTENEDOR", allocationSize = 1)
@Column(name = "ID_CONTENEDOR")
private Long id;


@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "ID_CLIENTE", nullable = false)
private Cliente cliente;


@Column(name = "PESO_KG", precision = 12, scale = 2, nullable = false)
private BigDecimal pesoKg;


@Column(name = "VOLUMEN_M3", precision = 12, scale = 3, nullable = false)
private BigDecimal volumenM3;


@Column(name = "ESTADO_TRACKING", length = 40)
private String estadoTracking;
}