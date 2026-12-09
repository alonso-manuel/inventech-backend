package pe.edu.inventech.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Valor de una característica en la ficha técnica de un producto (ej. Procesador = Intel Core i7). */
@Entity
@Table(name = "producto_caracteristica")
@Getter
@Setter
@NoArgsConstructor
public class ProductoCaracteristica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto_caracteristica")
    private Integer idProductoCaracteristica;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_caracteristica", nullable = false)
    private Caracteristica caracteristica;

    @Column(name = "valor", nullable = false, length = 150)
    private String valor;
}
