package pe.edu.inventech.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Detalle de un producto con su ficha técnica. */
public record ProductoResponse(
        Integer idProducto,
        String sku,
        String nombre,
        String descripcion,
        Integer idCategoria,
        String categoria,
        Integer idSubcategoria,
        String subcategoria,
        Integer idMarca,
        String marca,
        String modelo,
        String numeroParte,
        String upc,
        Integer garantiaMeses,
        BigDecimal precioReferenciaUsd,
        Integer stockMinimo,
        Boolean controlaSerie,
        Boolean activo,
        LocalDateTime fechaCreacion,
        List<ValorCaracteristicaResponse> caracteristicas) {
}
