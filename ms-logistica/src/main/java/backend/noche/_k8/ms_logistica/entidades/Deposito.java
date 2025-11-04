package backend.noche._k8.ms_logistica.entidades;

import java.io.Serializable;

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
@Table(name = "DEPOSITO")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Deposito implements Serializable {
@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_DEPOSITO")
@SequenceGenerator(name = "SEQ_DEPOSITO", sequenceName = "SEQ_DEPOSITO", allocationSize = 1)
@Column(name = "ID_DEPOSITO")
private Long id;


@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "ID_UBICACION", nullable = false)
private Ubicacion ubicacion;


@Column(name = "NOMBRE", nullable = false, length = 100)
private String nombre;


@Column(name = "DESCRIPCION", length = 200)
private String descripcion;


}