package pe.edu.inventech.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Fila del listado de compras. total = suma de cantidad x costo, en la moneda de la compra. */
public record CompraResumenResponse(
        Integer idCompra,
        LocalDate fechaCompra,
        String rucProveedor,
        String proveedor,
        String tipoComprobante,
        String numeroComprobante,
        String moneda,
        BigDecimal total,
        String almacen,
        String estado,
        String usuario) {
}
