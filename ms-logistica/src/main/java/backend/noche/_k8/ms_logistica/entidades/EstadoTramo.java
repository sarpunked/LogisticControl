package backend.noche._k8.ms_logistica.entidades;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Table(name = "ESTADO_TRAMO")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EstadoTramo implements Serializable {
@Id
@Column(name = "ID_ESTADO_TRAMO")
private Long id; // catálogo: se carga por script


@Column(name = "CODIGO", nullable = false, unique = true, length = 50)
private String codigo;


@Column(name = "DESCRIPCION", nullable = false, length = 200)
private String descripcion;

}
