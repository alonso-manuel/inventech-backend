package pe.edu.inventech.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

public record SalidaRequest(
        @NotBlank(message = "El tipo es obligatorio")
        @Pattern(regexp = "VENTA|DESPACHO|ARMADO", message = "El tipo debe ser VENTA, DESPACHO o ARMADO")
        String tipo,

        @NotNull(message = "El almacén es obligatorio")
        Integer idAlmacen,

        @Size(max = 30, message = "Máximo 30 caracteres")
        String documentoReferencia,

        @Size(max = 150, message = "Máximo 150 caracteres")
        String destinatario,

        @Size(max = 300, message = "Máximo 300 caracteres")
        String observacion,

        @NotEmpty(message = "La salida debe tener al menos un producto")
        @Valid
        List<LineaMovimientoRequest> detalles) {
}
