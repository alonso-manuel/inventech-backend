package pe.edu.inventech.dto;

import java.time.LocalDateTime;

public record InventarioResponse(
        Integer idInventario,
        Integer idProducto,
        String sku,
        String producto,
        Integer idAlmacen,
        String almacen,
        Integer stock,
        Integer stockMinimo,
        LocalDateTime fechaActualizacion) {
}
