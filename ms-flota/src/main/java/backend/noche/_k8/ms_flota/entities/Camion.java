package backend.noche._k8.ms_flota.entities;

import java.io.Serializable;
import java.math.BigDecimal;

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
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Table(name = "CAMION",
uniqueConstraints = @UniqueConstraint(name = "UK_CAMION__DOMINIO", columnNames = "DOMINIO"),
indexes = {
@Index(name = "IX_CAMION__TRANSPORTISTA", columnList = "ID_TRANSPORTISTA")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Camion implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_CAMION")
    @SequenceGenerator(name = "SEQ_CAMION", sequenceName = "SEQ_CAMION", allocationSize = 1)
    @Column(name = "ID_CAMION")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "ID_TRANSPORTISTA")
    private Transportista transportista; 

    @Column(name = "DOMINIO", nullable = false, length = 15)
    private String dominio;

    @Column(name = "CAPACIDAD_PESO_KG", precision = 12, scale = 2, nullable = false)
    private BigDecimal capacidadPesoKg; 

    @Column(name = "CAPACIDAD_VOLUMEN_M3", precision = 12, scale = 3, nullable = false)
    private BigDecimal capacidadVolumenM3; 

    @Column(name = "COSTO_BASE_KM", precision = 12, scale = 2, nullable = false)
    private BigDecimal costoBaseKm; 

    @Column(name = "CONSUMO_PROM_LITROS_KM", precision = 8, scale = 4, nullable = false)
    private BigDecimal consumoPromLitrosKm;

    @Column(name = "DISPONIBLE", length = 1)
    private Boolean disponible;
}