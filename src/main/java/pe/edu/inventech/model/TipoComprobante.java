package pe.edu.inventech.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Factura, boleta o guía de remisión. */
@Entity
@Table(name = "tipo_comprobante")
@Getter
@Setter
@NoArgsConstructor
public class TipoComprobante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tipo_comprobante")
    private Integer idTipoComprobante;

    @Column(name = "nombre", nullable = false, length = 30, unique = true)
    private String nombre;
}
