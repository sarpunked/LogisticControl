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
@Table(name = "RUTA")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Ruta implements Serializable {
@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_RUTA")
@SequenceGenerator(name = "SEQ_RUTA", sequenceName = "SEQ_RUTA", allocationSize = 1)
@Column(name = "ID_RUTA")
private Long id;


@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "ID_SOLICITUD", nullable = false)
private Solicitud solicitud;


@Column(name = "CANT_TRAMOS")
private Integer cantTramos;


@Column(name = "CANT_DEPOSITOS")
private Integer cantDepositos;

}