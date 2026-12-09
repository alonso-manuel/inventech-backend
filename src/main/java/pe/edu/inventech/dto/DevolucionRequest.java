package pe.edu.inventech.dto;

import jakarta.validation.constraints.*;

/** Devolución de una línea de salida. destino REINGRESO vuelve al stock; BAJA se descarta. */
public record DevolucionRequest(
        @NotNull(message = "La línea de salida es obligatoria")
        Integer idDetalleSalida,

        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad debe ser mayor a 0")
        Integer cantidad,

        @NotBlank(message = "El motivo es obligatorio")
        @Size(max = 300, message = "Máximo 300 caracteres")
        String motivo,

        @NotBlank(message = "El destino es obligatorio")
        @Pattern(regexp = "REINGRESO|BAJA", message = "El destino debe ser REINGRESO o BAJA")
        String destino,

        @NotNull(message = "El almacén que recibe es obligatorio")
        Integer idAlmacen) {
}
