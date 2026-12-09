package pe.edu.inventech.dto;

import jakarta.validation.constraints.*;

/**
 * Datos para actualizar un usuario. La contraseña es opcional:
 * si llega vacía o null, se mantiene la actual.
 */
public record UsuarioUpdateRequest(
        @NotBlank(message = "Los nombres son obligatorios")
        @Size(max = 100, message = "Máximo 100 caracteres")
        String nombres,

        @NotBlank(message = "Los apellidos son obligatorios")
        @Size(max = 100, message = "Máximo 100 caracteres")
        String apellidos,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato válido")
        @Size(max = 150, message = "Máximo 150 caracteres")
        String email,

        @NotNull(message = "El rol es obligatorio")
        Integer idRol,

        @NotNull(message = "Indique si el usuario está activo")
        Boolean activo,

        String password) {
}
