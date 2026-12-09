package pe.edu.inventech.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AlmacenRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 60, message = "Máximo 60 caracteres")
        String nombre,

        @Size(max = 200, message = "Máximo 200 caracteres")
        String direccion,

        Boolean activo) {
}
