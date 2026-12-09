package pe.edu.inventech.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Fila del kardex. "documento" describe el origen: Compra #5, Salida #3, Ajuste... */
public record MovimientoResponse(
        Long idMovimiento,
        LocalDateTime fecha,
        Integer idProducto,
        String sku,
        String producto,
        Integer idAlmacen,
        String almacen,
        String tipo,
        Integer cantidad,
        Integer stockAnterior,
        Integer stockResultante,
        BigDecimal costoUnitario,
        String motivo,
        String documento,
        String numeroSerie,
        String usuario) {
}
