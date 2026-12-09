package pe.edu.inventech.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Línea de una salida o traslado. Si el producto controla serie, "idsUnidades" debe traer
 * exactamente "cantidad" unidades DISPONIBLES del almacén de origen; si no, se deja vacío.
 */
public record LineaMovimientoRequest(
        @NotNull(message = "El producto es obligatorio")
        Integer idProducto,

        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad debe ser mayor a 0")
        @Max(value = 500, message = "Máximo 500 unidades por línea")
        Integer cantidad,

        List<@NotNull Integer> idsUnidades) {
}
