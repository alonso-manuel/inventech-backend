package pe.edu.inventech.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record TrasladoRequest(
        @NotNull(message = "El almacén de origen es obligatorio")
        Integer idAlmacenOrigen,

        @NotNull(message = "El almacén de destino es obligatorio")
        Integer idAlmacenDestino,

        @Size(max = 300, message = "Máximo 300 caracteres")
        String observacion,

        @NotEmpty(message = "El traslado debe tener al menos un producto")
        @Valid
        List<LineaMovimientoRequest> detalles) {
}
