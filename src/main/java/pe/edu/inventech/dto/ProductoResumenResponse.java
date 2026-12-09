package pe.edu.inventech.dto;

import java.math.BigDecimal;

/** Fila del listado de productos. */
public record ProductoResumenResponse(
        Integer idProducto,
        String sku,
        String nombre,
        String categoria,
        String subcategoria,
        String marca,
        String modelo,
        BigDecimal precioReferenciaUsd,
        Integer stockMinimo,
        Boolean activo) {
}
