package pe.edu.inventech.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record CompraResponse(
        Integer idCompra,
        Integer idProveedor,
        String rucProveedor,
        String proveedor,
        Integer idTipoComprobante,
        String tipoComprobante,
        String numeroComprobante,
        LocalDate fechaCompra,
        String moneda,
        BigDecimal tipoCambio,
        Integer idAlmacen,
        String almacen,
        String estado,
        String observacion,
        String usuario,
        LocalDateTime fechaRegistro,
        BigDecimal total,
        List<DetalleCompraResponse> detalles) {
}
