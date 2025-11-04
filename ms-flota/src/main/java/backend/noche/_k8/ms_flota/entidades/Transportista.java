package backend.noche._k8.ms_flota.entidades;


import java.io.Serializable;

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
@Table(name = "TRANSPORTISTA")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Transportista implements Serializable {
@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_TRANSPORTISTA")
@SequenceGenerator(name = "SEQ_TRANSPORTISTA", sequenceName = "SEQ_TRANSPORTISTA", allocationSize = 1)
@Column(name = "ID_TRANSPORTISTA")
private Long id;


@Column(name = "NOMBRE", nullable = false, length = 120)
private String nombre;


@Column(name = "TELEFONO", length = 40)
private String telefono;


}