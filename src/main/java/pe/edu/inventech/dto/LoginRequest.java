package pe.edu.inventech.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Datos que envía el frontend para iniciar sesión. */
public record LoginRequest(
        @Schema(example = "admin@inventech.pe")
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato válido")
        String email,

        @Schema(example = "Inventech2026*")
        @NotBlank(message = "La contraseña es obligatoria")
        String password) {
}
