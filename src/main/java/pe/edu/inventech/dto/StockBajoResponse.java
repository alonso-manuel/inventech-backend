package pe.edu.inventech.dto;

public record StockBajoResponse(Integer idProducto, String sku, String producto,
                                Integer stockMinimo, Integer stockTotal) {
}
