package pe.edu.inventech.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import pe.edu.inventech.model.Usuario;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Genera el token JWT que se entrega al iniciar sesión.
 * El token va firmado con HS256 y la clave secreta de application.properties (app.jwt.secret).
 * Contenido (claims): sub = correo, rol = ADMIN/GERENTE/..., idUsuario y nombre.
 * No toquen esta parte compas.
 */
@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final long horasExpiracion;

    public JwtService(JwtEncoder jwtEncoder,
                      @Value("${app.jwt.expiracion-horas:8}") long horasExpiracion) {
        this.jwtEncoder = jwtEncoder;
        this.horasExpiracion = horasExpiracion;
    }

    /** Resultado de generar un token: el texto del token y su fecha de expiración. */
    public record TokenGenerado(String token, Instant expiraEn) {
    }

    public TokenGenerado generarToken(Usuario usuario) {
        Instant ahora = Instant.now();
        Instant expira = ahora.plus(horasExpiracion, ChronoUnit.HOURS);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("inventech")
                .issuedAt(ahora)
                .expiresAt(expira)
                .subject(usuario.getEmail())
                .claim("rol", usuario.getRol().getNombre())
                .claim("idUsuario", usuario.getIdUsuario())
                .claim("nombre", usuario.getNombres() + " " + usuario.getApellidos())
                .build();

        JwsHeader cabecera = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(cabecera, claims)).getTokenValue();
        return new TokenGenerado(token, expira);
    }
}
