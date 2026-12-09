package pe.edu.inventech.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Datos para crear o actualizar una marca. activo es opcional (por defecto true). */
public record MarcaRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 50, message = "Máximo 50 caracteres")
        String nombre,

        Boolean activo) {
}
