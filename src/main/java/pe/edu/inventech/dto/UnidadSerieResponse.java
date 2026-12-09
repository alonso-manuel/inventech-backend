package pe.edu.inventech.dto;

import java.time.LocalDateTime;

public record UnidadSerieResponse(
        Integer idUnidad,
        Integer idProducto,
        String sku,
        String producto,
        String numeroSerie,
        Integer idAlmacen,
        String almacen,
        String estado,
        LocalDateTime fechaIngreso,
        Integer idCompra) {
}
