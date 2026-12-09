package pe.edu.inventech.dto;

public record DetalleSalidaResponse(
        Integer idDetalleSalida,
        Integer idProducto,
        String sku,
        String producto,
        Integer idUnidad,
        String numeroSerie,
        Integer cantidad,
        Long cantidadDevuelta) {
}
