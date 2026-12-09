package pe.edu.inventech.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Registro de auditoría (tabla auditoria): inicios de sesión exitosos y fallidos,
 * y operaciones de escritura (CREAR, ACTUALIZAR, ELIMINAR, ANULAR).
 */
@Entity
@Table(name = "auditoria")
@Getter
@Setter
@NoArgsConstructor
public class Auditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_auditoria")
    private Long idAuditoria;

    /** Usuario que realizó la acción; es NULL en un intento de login fallido. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    /** Correo con el que se intentó iniciar sesión (solo en LOGIN_FALLIDO). */
    @Column(name = "email_intento", length = 150)
    private String emailIntento;

    @Column(name = "accion", nullable = false, length = 20)
    private String accion;

    /** Tabla afectada (por ejemplo "producto"). */
    @Column(name = "entidad", length = 50)
    private String entidad;

    /** Id del registro afectado. */
    @Column(name = "id_entidad")
    private Integer idEntidad;

    @Column(name = "detalle", length = 500)
    private String detalle;

    @Column(name = "ip", length = 45)
    private String ip;

    @Column(name = "fecha", nullable = false, updatable = false)
    private LocalDateTime fecha;

    @PrePersist
    void antesDeInsertar() {
        if (fecha == null) {
            fecha = LocalDateTime.now();
        }
    }
}
