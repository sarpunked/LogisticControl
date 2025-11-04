package backend.noche._k8.ms_flota.entidades;

import java.io.Serializable;
import java.time.LocalDateTime;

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
@Table(name = "BLOQUEO_DISPONIBILIDAD",
indexes = {
@Index(name = "IX_BLOQ__CAMION", columnList = "ID_CAMION"),
@Index(name = "IX_BLOQ__TRAMO", columnList = "ID_TRAMO")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BloqueoDisponibilidad implements Serializable {
@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_BLOQUEO_DISP")
@SequenceGenerator(name = "SEQ_BLOQUEO_DISP", sequenceName = "SEQ_BLOQUEO_DISP", allocationSize = 1)
@Column(name = "ID_BLOQUEO")
private Long id;


@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "ID_CAMION", nullable = false)
private Camion camion;


@Column(name = "ID_TRAMO")
private Long idTramo; 

@Column(name = "DESDE", nullable = false)
private LocalDateTime desde;


@Column(name = "HASTA")
private LocalDateTime hasta; 

@Column(name = "MOTIVO", length = 200)
private String motivo;

}