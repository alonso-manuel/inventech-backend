package pe.edu.inventech.dto;

import java.time.LocalDateTime;

public record TrasladoResumenResponse(
        Integer idTraslado,
        LocalDateTime fecha,
        String almacenOrigen,
        String almacenDestino,
        Long totalUnidades,
        String usuario) {
}
