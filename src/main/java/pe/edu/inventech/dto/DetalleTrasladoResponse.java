package pe.edu.inventech.dto;

public record DetalleTrasladoResponse(
        Integer idDetalleTraslado,
        Integer idProducto,
        String sku,
        String producto,
        Integer idUnidad,
        String numeroSerie,
        Integer cantidad) {
}
