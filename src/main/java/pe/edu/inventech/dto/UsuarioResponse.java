package pe.edu.inventech.dto;

import java.time.LocalDateTime;

/** Datos de un usuario que devuelve la API (nunca incluye la contraseña). */
public record UsuarioResponse(
        Integer idUsuario,
        String nombres,
        String apellidos,
        String email,
        Integer idRol,
        String rol,
        Boolean activo,
        LocalDateTime fechaCreacion,
        LocalDateTime ultimoAcceso) {
}
