package pe.edu.inventech.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Línea de salida. Con serie: una fila por unidad (cantidad 1). Sin serie: unidad null. */
@Entity
@Table(name = "detalle_salida")
@Getter
@Setter
@NoArgsConstructor
public class DetalleSalida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detalle_salida")
    private Integer idDetalleSalida;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_salida", nullable = false)
    private Salida salida;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_unidad")
    private UnidadSerie unidad;

    @Column(name = "cantidad", nullable = false)
    private Integer cantidad;
}
