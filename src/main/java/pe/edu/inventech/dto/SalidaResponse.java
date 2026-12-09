package pe.edu.inventech.dto;

import java.time.LocalDateTime;
import java.util.List;

public record SalidaResponse(
        Integer idSalida,
        String tipo,
        Integer idAlmacen,
        String almacen,
        String documentoReferencia,
        String destinatario,
        LocalDateTime fechaSalida,
        String estado,
        String observacion,
        String usuario,
        List<DetalleSalidaResponse> detalles) {
}
