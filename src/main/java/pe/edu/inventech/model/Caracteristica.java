package pe.edu.inventech.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Atributo de la ficha técnica (Procesador, Memoria RAM, Pulgadas...). */
@Entity
@Table(name = "caracteristica")
@Getter
@Setter
@NoArgsConstructor
public class Caracteristica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_caracteristica")
    private Integer idCaracteristica;

    @Column(name = "nombre", nullable = false, length = 50, unique = true)
    private String nombre;

    /** Si es true, la característica se ofrece como filtro en el catálogo. */
    @Column(name = "es_filtro", nullable = false)
    private Boolean esFiltro = false;
}
