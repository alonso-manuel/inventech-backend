package pe.edu.inventech.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

/**
 * Obtiene los datos del usuario que hizo la petición, leyéndolos del token JWT.
 * Regla de seguridad: el usuario de una operación se toma del token, nunca del body.
 */
@Component
public class UsuarioActual {

    public Integer id() {
        Object valor = jwt().getClaim("idUsuario");
        return valor instanceof Number numero ? numero.intValue() : null;
    }

    public String email() {
        return jwt().getSubject();
    }

    private Jwt jwt() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken token) {
            return token.getToken();
        }
        throw new IllegalStateException("No hay un usuario autenticado con token JWT");
    }
}
