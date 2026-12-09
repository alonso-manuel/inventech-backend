package pe.edu.inventech.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Línea de traslado. Con serie: una fila por unidad (cantidad 1). */
@Entity
@Table(name = "detalle_traslado")
@Getter
@Setter
@NoArgsConstructor
public class DetalleTraslado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detalle_traslado")
    private Integer idDetalleTraslado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_traslado", nullable = false)
    private Traslado traslado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_unidad")
    private UnidadSerie unidad;

    @Column(name = "cantidad", nullable = false)
    private Integer cantidad;
}
