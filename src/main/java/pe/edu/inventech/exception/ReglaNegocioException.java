package pe.edu.inventech.exception;

import org.springframework.http.HttpStatus;

/**
 * Se lanza cuando una operación incumple una regla del negocio:
 * SKU repetido, stock insuficiente, serie duplicada, eliminar algo que está en uso, etc.
 * Por defecto responde HTTP 409 Conflict; se puede indicar otro estado (por ejemplo 400).
 */
public class ReglaNegocioException extends RuntimeException {

    private final HttpStatus estado;

    public ReglaNegocioException(String mensaje) {
        this(mensaje, HttpStatus.CONFLICT);
    }

    public ReglaNegocioException(String mensaje, HttpStatus estado) {
        super(mensaje);
        this.estado = estado;
    }

    public HttpStatus getEstado() {
        return estado;
    }
}
