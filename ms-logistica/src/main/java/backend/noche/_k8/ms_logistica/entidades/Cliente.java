package backend.noche._k8.ms_logistica.entidades;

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
@Table(name = "CLIENTE")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder

public class Cliente implements Serializable {
    
@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_CLIENTE")
@SequenceGenerator(name = "SEQ_CLIENTE", sequenceName = "SEQ_CLIENTE", allocationSize = 1)
@Column(name = "ID_CLIENTE")
private Long id;


@Column(name = "NOMBRE", nullable = false, length = 80)
private String nombre;


@Column(name = "APELLIDO", nullable = false, length = 80)
private String apellido;


@Column(name = "EMAIL", length = 120, unique = true)
private String email;


@Column(name = "TELEFONO", length = 40)
private String telefono;

}