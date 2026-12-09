package pe.edu.inventech.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Manejo centralizado de errores de la API.
 * Todas las respuestas de error usan el formato estándar ProblemDetail (RFC 9457):
 * { "status": 404, "title": "...", "detail": "...", "timestamp": "..." }
 * Así el frontend en Angular siempre recibe los errores con la misma forma.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** 404: el registro buscado no existe. */
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ProblemDetail manejarNoEncontrado(RecursoNoEncontradoException ex) {
        return crear(HttpStatus.NOT_FOUND, "Recurso no encontrado", ex.getMessage());
    }

    /** 409 (o el estado indicado): se incumplió una regla del negocio. */
    @ExceptionHandler(ReglaNegocioException.class)
    public ProblemDetail manejarReglaNegocio(ReglaNegocioException ex) {
        return crear(ex.getEstado(), "Regla de negocio", ex.getMessage());
    }

    /** 400: falló @Valid en el body. Devuelve cada campo con su mensaje en "errores". */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail manejarValidacion(MethodArgumentNotValidException ex) {
        Map<String, String> errores = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errores.putIfAbsent(error.getField(), error.getDefaultMessage()));
        ProblemDetail problema = crear(HttpStatus.BAD_REQUEST, "Datos inválidos",
                "Revise los campos marcados");
        problema.setProperty("errores", errores);
        return problema;
    }

    /** 400: el JSON enviado está mal formado o tiene tipos incorrectos. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail manejarJsonInvalido(HttpMessageNotReadableException ex) {
        return crear(HttpStatus.BAD_REQUEST, "Solicitud inválida",
                "El cuerpo de la solicitud no tiene un formato JSON válido");
    }

    /** 400: un parámetro de la URL tiene un tipo incorrecto (por ejemplo /api/productos/abc). */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail manejarTipoParametro(MethodArgumentTypeMismatchException ex) {
        return crear(HttpStatus.BAD_REQUEST, "Parámetro inválido",
                "El valor '" + ex.getValue() + "' no es válido para el parámetro '" + ex.getName() + "'");
    }

    /** 409: la base de datos rechazó la operación (clave única repetida, FK en uso, CHECK). */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail manejarIntegridad(DataIntegrityViolationException ex) {
        log.warn("Violación de integridad: {}", ex.getMostSpecificCause().getMessage());
        return crear(HttpStatus.CONFLICT, "Conflicto de datos",
                "La operación entra en conflicto con datos existentes (registro duplicado o en uso)");
    }

    /** 409: otro usuario modificó el mismo registro al mismo tiempo (bloqueo optimista con @Version). */
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ProblemDetail manejarConcurrencia(ObjectOptimisticLockingFailureException ex) {
        return crear(HttpStatus.CONFLICT, "Conflicto de concurrencia",
                "El registro fue modificado por otro usuario. Vuelva a intentarlo");
    }

    /** 403: el usuario está autenticado pero su rol no tiene permiso (@PreAuthorize). */
    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail manejarAccesoDenegado(AccessDeniedException ex) {
        return crear(HttpStatus.FORBIDDEN, "Acceso denegado",
                "No tiene permisos para realizar esta operación");
    }

    /** 401: credenciales incorrectas o sesión inválida. */
    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail manejarAutenticacion(AuthenticationException ex) {
        return crear(HttpStatus.UNAUTHORIZED, "No autenticado", "Credenciales inválidas");
    }

    /** 404: la ruta solicitada no existe. */
    @ExceptionHandler(NoResourceFoundException.class)
    public ProblemDetail manejarRutaInexistente(NoResourceFoundException ex) {
        return crear(HttpStatus.NOT_FOUND, "Ruta no encontrada",
                "No existe el recurso /" + ex.getResourcePath());
    }

    /** 500: cualquier error no previsto. Se registra en el log y no se exponen detalles internos. */
    @ExceptionHandler(Exception.class)
    public ProblemDetail manejarGeneral(Exception ex) {
        log.error("Error no controlado", ex);
        return crear(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno",
                "Ocurrió un error inesperado. Intente nuevamente");
    }

    /** Arma el ProblemDetail con título, detalle y fecha/hora del error. */
    private ProblemDetail crear(HttpStatus estado, String titulo, String detalle) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(estado, detalle);
        problema.setTitle(titulo);
        problema.setProperty("timestamp", Instant.now());
        return problema;
    }
}
