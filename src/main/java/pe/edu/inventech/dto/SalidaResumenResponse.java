package pe.edu.inventech.dto;

import java.time.LocalDateTime;

public record SalidaResumenResponse(
        Integer idSalida,
        LocalDateTime fechaSalida,
        String tipo,
        String almacen,
        String documentoReferencia,
        String destinatario,
        Long totalUnidades,
        String estado,
        String usuario) {
}
