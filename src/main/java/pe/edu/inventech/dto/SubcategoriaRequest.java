package pe.edu.inventech.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Datos para crear o actualizar una subcategoría.
 * idsCaracteristicas es la plantilla de ficha técnica (opcional; vacía = sin plantilla).
 */
public record SubcategoriaRequest(
        @NotNull(message = "La categoría es obligatoria")
        Integer idCategoria,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 60, message = "Máximo 60 caracteres")
        String nombre,

        Boolean activo,

        List<Integer> idsCaracteristicas) {
}
