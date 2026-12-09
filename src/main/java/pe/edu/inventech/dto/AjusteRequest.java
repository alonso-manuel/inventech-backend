package pe.edu.inventech.dto;

import jakarta.validation.constraints.*;

import java.util.List;

/**
 * Ajuste de inventario (conteo físico, merma, hallazgo).
 * POSITIVO con serie: "series" trae los números de serie nuevos.
 * NEGATIVO con serie: "idsUnidades" trae las unidades que se dan de baja.
 */
public record AjusteRequest(
        @NotNull(message = "El producto es obligatorio")
        Integer idProducto,

        @NotNull(message = "El almacén es obligatorio")
        Integer idAlmacen,

        @NotBlank(message = "El tipo es obligatorio")
        @Pattern(regexp = "POSITIVO|NEGATIVO", message = "El tipo debe ser POSITIVO o NEGATIVO")
        String tipo,

        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad debe ser mayor a 0")
        @Max(value = 500, message = "Máximo 500 unidades")
        Integer cantidad,

        @NotBlank(message = "El motivo es obligatorio")
        @Size(max = 250, message = "Máximo 250 caracteres")
        String motivo,

        List<@NotBlank @Size(max = 60) String> series,

        List<@NotNull Integer> idsUnidades) {
}
