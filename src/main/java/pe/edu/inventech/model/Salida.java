package pe.edu.inventech.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Salida de mercadería (venta, despacho o armado de equipos). */
@Entity
@Table(name = "salida")
@Getter
@Setter
@NoArgsConstructor
public class Salida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_salida")
    private Integer idSalida;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 15)
    private TipoSalida tipo;

    /** Almacén de origen. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_almacen", nullable = false)
    private Almacen almacen;

    @Column(name = "documento_referencia", length = 30)
    private String documentoReferencia;

    @Column(name = "destinatario", length = 150)
    private String destinatario;

    @Column(name = "fecha_salida", nullable = false, updatable = false)
    private LocalDateTime fechaSalida;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 15)
    private EstadoSalida estado = EstadoSalida.REGISTRADA;

    @Column(name = "observacion", length = 300)
    private String observacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @OneToMany(mappedBy = "salida", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleSalida> detalles = new ArrayList<>();

    public void agregarDetalle(DetalleSalida detalle) {
        detalle.setSalida(this);
        detalles.add(detalle);
    }

    @PrePersist
    void antesDeInsertar() {
        if (fechaSalida == null) {
            fechaSalida = LocalDateTime.now();
        }
    }
}
