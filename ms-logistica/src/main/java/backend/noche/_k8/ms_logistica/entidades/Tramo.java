package backend.noche._k8.ms_logistica.entidades;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "TRAMO",
        uniqueConstraints = @UniqueConstraint(
                name = "UK_TRAMO__RUTA_ORDEN",
                columnNames = {"ID_RUTA", "ORDEN"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tramo implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_TRAMO")
    @SequenceGenerator(name = "SEQ_TRAMO", sequenceName = "SEQ_TRAMO", allocationSize = 1)
    @Column(name = "ID_TRAMO")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_RUTA", nullable = false)
    private Ruta ruta;

    @Column(name = "ORDEN", nullable = false)
    private Integer orden;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_UBICACION_ORIGEN", nullable = false)
    private Ubicacion origen;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_UBICACION_DESTINO", nullable = false)
    private Ubicacion destino;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_ESTADO_TRAMO", nullable = false)
    private EstadoTramo estado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_TIPO_TRAMO", nullable = false)
    private TipoTramo tipo;

    // Referencia externa a CAMION (Flota)
    @Column(name = "ID_CAMION")
    private Long idCamion;

    // =============================
    // CAMPOS FALTANTES DEL DER
    // =============================
    @Column(name = "DIST_KM", precision = 10, scale = 2)
    private BigDecimal distKm;

    @Column(name = "TIEMPO_APROX_HS", precision = 10, scale = 2)
    private BigDecimal tiempoAproxHs;

    // =============================
    // COSTOS / FECHAS
    // =============================
    @Column(name = "COSTO_APROX", precision = 14, scale = 2)
    private BigDecimal costoAprox;

    @Column(name = "COSTO_REAL", precision = 14, scale = 2)
    private BigDecimal costoReal;

    @Column(name = "FC_ESTIMADA_INICIO")
    private LocalDateTime fcEstimadaInicio;

    @Column(name = "FC_ESTIMADA_FIN")
    private LocalDateTime fcEstimadaFin;

    @Column(name = "FC_REAL_INICIO")
    private LocalDateTime fcRealInicio;

    @Column(name = "FC_REAL_FIN")
    private LocalDateTime fcRealFin;
}
