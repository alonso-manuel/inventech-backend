package pe.edu.inventech.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Equipo físico identificado por su número de serie. */
@Entity
@Table(name = "unidad_serie")
@Getter
@Setter
@NoArgsConstructor
public class UnidadSerie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_unidad")
    private Integer idUnidad;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;

    @Column(name = "numero_serie", nullable = false, length = 60)
    private String numeroSerie;

    /** Ubicación actual de la unidad. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_almacen", nullable = false)
    private Almacen almacen;

    /** Compra con la que ingresó (null si ingresó por ajuste). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_detalle_compra")
    private DetalleCompra detalleCompra;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 15)
    private EstadoUnidad estado = EstadoUnidad.DISPONIBLE;

    @Column(name = "fecha_ingreso", nullable = false, updatable = false)
    private LocalDateTime fechaIngreso;

    @PrePersist
    void antesDeInsertar() {
        if (fechaIngreso == null) {
            fechaIngreso = LocalDateTime.now();
        }
    }
}
