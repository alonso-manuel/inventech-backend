package pe.edu.inventech.exception;

/**
 * Se lanza cuando se busca un registro que no existe (por ejemplo, un producto con un id inválido).
 * El GlobalExceptionHandler la convierte en una respuesta HTTP 404 Not Found.
 */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }

    /** Atajo para el caso más común: "Producto con id 10 no existe". */
    public RecursoNoEncontradoException(String recurso, Object id) {
        super(recurso + " con id " + id + " no existe");
    }
}
