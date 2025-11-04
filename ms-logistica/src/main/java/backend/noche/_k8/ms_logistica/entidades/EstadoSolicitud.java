package backend.noche._k8.ms_logistica.entidades;

import java.io.Serializable;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name = "ESTADO_SOLICITUD")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EstadoSolicitud implements Serializable {
@Id
@Column(name = "ID_ESTADO_SOLICITUD")
private Long id; // catálogo: se carga por script, sin secuencia


@Column(name = "CODIGO", nullable = false, unique = true, length = 50)
private String codigo;


@Column(name = "DESCRIPCION", nullable = false, length = 200)
private String descripcion;

}