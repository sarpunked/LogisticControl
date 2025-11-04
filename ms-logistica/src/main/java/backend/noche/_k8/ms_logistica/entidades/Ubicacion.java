package backend.noche._k8.ms_logistica.entidades;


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
@Table(name = "UBICACION")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Ubicacion implements Serializable {
@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_UBICACION")
@SequenceGenerator(name = "SEQ_UBICACION", sequenceName = "SEQ_UBICACION", allocationSize = 1)
@Column(name = "ID_UBICACION")
private Long id;


@Column(name = "DIRECCION_TEXTUAL", length = 200)
private String direccionTextual;


@Column(name = "LAT", precision = 10, scale = 6, nullable = false)
private BigDecimal lat;


@Column(name = "LNG", precision = 10, scale = 6, nullable = false)
private BigDecimal lng;

}