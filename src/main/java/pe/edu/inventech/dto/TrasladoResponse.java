package pe.edu.inventech.dto;

import java.time.LocalDateTime;
import java.util.List;

public record TrasladoResponse(
        Integer idTraslado,
        Integer idAlmacenOrigen,
        String almacenOrigen,
        Integer idAlmacenDestino,
        String almacenDestino,
        LocalDateTime fecha,
        String observacion,
        String usuario,
        List<DetalleTrasladoResponse> detalles) {
}
