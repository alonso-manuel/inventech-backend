package pe.edu.inventech.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AnulacionRequest(
        @NotBlank(message = "El motivo es obligatorio")
        @Size(max = 250, message = "Máximo 250 caracteres")
        String motivo) {
}
