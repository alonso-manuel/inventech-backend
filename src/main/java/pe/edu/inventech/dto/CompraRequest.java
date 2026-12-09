package pe.edu.inventech.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Datos para registrar una compra. El usuario se toma del token, no del body. */
public record CompraRequest(
        @NotNull(message = "El proveedor es obligatorio")
        Integer idProveedor,

        @NotNull(message = "El tipo de comprobante es obligatorio")
        Integer idTipoComprobante,

        @NotBlank(message = "El número de comprobante es obligatorio")
        @Size(max = 30, message = "Máximo 30 caracteres")
        String numeroComprobante,

        @NotNull(message = "La fecha de compra es obligatoria")
        @PastOrPresent(message = "La fecha de compra no puede ser futura")
        LocalDate fechaCompra,

        @NotBlank(message = "La moneda es obligatoria")
        @Pattern(regexp = "PEN|USD", message = "La moneda debe ser PEN o USD")
        String moneda,

        @DecimalMin(value = "0.0001", message = "El tipo de cambio debe ser mayor a 0")
        @Digits(integer = 4, fraction = 4, message = "Formato de tipo de cambio inválido")
        BigDecimal tipoCambio,

        @NotNull(message = "El almacén es obligatorio")
        Integer idAlmacen,

        @Size(max = 300, message = "Máximo 300 caracteres")
        String observacion,

        @NotEmpty(message = "La compra debe tener al menos un producto")
        @Valid
        List<DetalleCompraRequest> detalles) {
}
