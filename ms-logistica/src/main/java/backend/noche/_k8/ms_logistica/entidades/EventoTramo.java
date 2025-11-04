package backend.noche._k8.ms_logistica.entidades;

import java.io.Serializable;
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
@Table(name = "EVENTO_TRAMO")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EventoTramo implements Serializable {
@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_EVENTO_TRAMO")
@SequenceGenerator(name = "SEQ_EVENTO_TRAMO", sequenceName = "SEQ_EVENTO_TRAMO", allocationSize = 1)
@Column(name = "ID_EVENTO")
private Long id;


@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "ID_TRAMO", nullable = false)
private Tramo tramo;


@Column(name = "TIPO_EVENTO", nullable = false, length = 50)
private String tipoEvento;


@Column(name = "FECHA_HORA", nullable = false)
private LocalDateTime fechaHora;


@Column(name = "DETALLE", length = 400)
private String detalle;

}