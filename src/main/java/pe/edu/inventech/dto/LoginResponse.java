package pe.edu.inventech.dto;

import java.time.Instant;

/** Respuesta del login: el token JWT y los datos del usuario para el frontend. */
public record LoginResponse(
        String token,
        String tipo,
        Instant expiraEn,
        UsuarioResponse usuario) {
}
