package pe.edu.inventech.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Línea de la compra. Si el producto controla serie, "series" debe traer exactamente
 * "cantidad" números de serie distintos; si no, se deja vacío.
 */
public record DetalleCompraRequest(
        @NotNull(message = "El producto es obligatorio")
        Integer idProducto,

        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad debe ser mayor a 0")
        @Max(value = 500, message = "Máximo 500 unidades por línea")
        Integer cantidad,

        @NotNull(message = "El costo unitario es obligatorio")
        @DecimalMin(value = "0.00", message = "El costo no puede ser negativo")
        @Digits(integer = 10, fraction = 2, message = "Formato de costo inválido")
        BigDecimal costoUnitario,

        List<@NotBlank(message = "La serie no puede estar vacía")
             @Size(max = 60, message = "Máximo 60 caracteres por serie") String> series) {
}
