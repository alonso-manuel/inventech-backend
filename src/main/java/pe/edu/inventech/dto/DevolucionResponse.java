package pe.edu.inventech.dto;

import java.time.LocalDateTime;

public record DevolucionResponse(
        Integer idDevolucion,
        Integer idSalida,
        Integer idDetalleSalida,
        String sku,
        String producto,
        String numeroSerie,
        Integer cantidad,
        String motivo,
        String destino,
        String almacen,
        LocalDateTime fecha,
        String usuario) {
}
