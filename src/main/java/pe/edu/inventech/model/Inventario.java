package pe.edu.inventech.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Stock actual de un producto en un almacén.
 * @Version activa el bloqueo optimista: si dos operaciones modifican el mismo stock a la vez,
 * la segunda falla (409) en lugar de pisar el valor de la primera.
 */
@Entity
@Table(name = "inventario")
@Getter
@Setter
@NoArgsConstructor
public class Inventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_inventario")
    private Integer idInventario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_almacen", nullable = false)
    private Almacen almacen;

    @Column(name = "stock", nullable = false)
    private Integer stock = 0;

    @Version
    @Column(name = "version", nullable = false)
    private Integer version;

    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;

    @PrePersist
    @PreUpdate
    void marcarFecha() {
        fechaActualizacion = LocalDateTime.now();
    }
}
