package pe.edu.inventech.dto;

import java.math.BigDecimal;
import java.util.List;

public record DetalleCompraResponse(
        Integer idDetalleCompra,
        Integer idProducto,
        String sku,
        String producto,
        Integer cantidad,
        BigDecimal costoUnitario,
        BigDecimal subtotal,
        List<String> series) {
}
