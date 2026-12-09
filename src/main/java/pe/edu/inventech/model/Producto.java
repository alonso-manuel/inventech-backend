package pe.edu.inventech.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Producto del catálogo con su ficha técnica (valores de características). */
@Entity
@Table(name = "producto")
@Getter
@Setter
@NoArgsConstructor
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    private Integer idProducto;

    @Column(name = "sku", nullable = false, length = 20, unique = true)
    private String sku;

    @Column(name = "nombre", nullable = false, length = 200)
    private String nombre;

    @Column(name = "descripcion")
    private String descripcion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_subcategoria", nullable = false)
    private Subcategoria subcategoria;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_marca", nullable = false)
    private Marca marca;

    @Column(name = "modelo", length = 80)
    private String modelo;

    @Column(name = "numero_parte", length = 50)
    private String numeroParte;

    @Column(name = "upc", length = 13)
    private String upc;

    @Column(name = "garantia_meses", nullable = false)
    private Integer garantiaMeses = 0;

    @Column(name = "precio_referencia_usd", precision = 12, scale = 2)
    private BigDecimal precioReferenciaUsd;

    @Column(name = "stock_minimo", nullable = false)
    private Integer stockMinimo = 0;

    /** true: cada unidad se registra con su número de serie. */
    @Column(name = "controla_serie", nullable = false)
    private Boolean controlaSerie = true;

    @Column(name = "activo", nullable = false)
    private Boolean activo = true;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    /** Ficha técnica. Se guarda y elimina junto con el producto (cascade + orphanRemoval). */
    @OneToMany(mappedBy = "producto", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductoCaracteristica> caracteristicas = new ArrayList<>();

    /** Agrega un valor a la ficha técnica manteniendo los dos lados de la relación. */
    public void agregarCaracteristica(Caracteristica caracteristica, String valor) {
        ProductoCaracteristica pc = new ProductoCaracteristica();
        pc.setProducto(this);
        pc.setCaracteristica(caracteristica);
        pc.setValor(valor);
        caracteristicas.add(pc);
    }

    @PrePersist
    void antesDeInsertar() {
        if (fechaCreacion == null) {
            fechaCreacion = LocalDateTime.now();
        }
    }
}
