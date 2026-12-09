package pe.edu.inventech.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

/**
 * Respuestas de error que genera Spring Security antes de llegar a los controladores:
 * 401 (sin token o token inválido/expirado) y 403 (el rol no tiene permiso).
 * Usan el mismo formato ProblemDetail que el GlobalExceptionHandler.
 */
@Component
public class RespuestasSeguridad {

    /** 401: la petición no trae token o el token no es válido. */
    public AuthenticationEntryPoint noAutenticado() {
        return (request, response, ex) -> escribir(request, response, 401, "No autenticado",
                "Debe iniciar sesión o su sesión expiró");
    }

    /** 403: el usuario está autenticado pero su rol no tiene permiso. */
    public AccessDeniedHandler accesoDenegado() {
        return (request, response, ex) -> escribir(request, response, 403, "Acceso denegado",
                "No tiene permisos para realizar esta operación");
    }

    private void escribir(HttpServletRequest request, HttpServletResponse response,
                          int estado, String titulo, String detalle) throws IOException {
        response.setStatus(estado);
        response.setContentType("application/problem+json");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        String json = "{\"type\":\"about:blank\",\"title\":\"" + titulo + "\",\"status\":" + estado
                + ",\"detail\":\"" + detalle + "\",\"instance\":\"" + request.getRequestURI()
                + "\",\"timestamp\":\"" + Instant.now() + "\"}";
        response.getWriter().write(json);
    }
}
