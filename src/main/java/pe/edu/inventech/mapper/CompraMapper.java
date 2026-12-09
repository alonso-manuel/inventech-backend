package pe.edu.inventech.mapper;

import pe.edu.inventech.dto.CompraResponse;
import pe.edu.inventech.dto.CompraResumenResponse;
import pe.edu.inventech.dto.DetalleCompraResponse;
import pe.edu.inventech.model.Compra;
import pe.edu.inventech.model.DetalleCompra;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public final class CompraMapper {

    private CompraMapper() {
    }

    public static CompraResumenResponse toResumen(Compra c, BigDecimal total) {
        return new CompraResumenResponse(c.getIdCompra(), c.getFechaCompra(), c.getProveedor().getRuc(),
                c.getProveedor().getRazonSocial(), c.getTipoComprobante().getNombre(), c.getNumeroComprobante(),
                c.getMoneda(), total, c.getAlmacen().getNombre(), c.getEstado().name(), c.getUsuario().getEmail());
    }

    /** seriesPorDetalle: números de serie agrupados por id de detalle. */
    public static CompraResponse toResponse(Compra c, Map<Integer, List<String>> seriesPorDetalle) {
        List<DetalleCompraResponse> detalles = c.getDetalles().stream()
                .map(d -> toResponse(d, seriesPorDetalle.getOrDefault(d.getIdDetalleCompra(), List.of())))
                .toList();
        BigDecimal total = c.getDetalles().stream().map(DetalleCompra::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CompraResponse(c.getIdCompra(), c.getProveedor().getIdProveedor(), c.getProveedor().getRuc(),
                c.getProveedor().getRazonSocial(), c.getTipoComprobante().getIdTipoComprobante(),
                c.getTipoComprobante().getNombre(), c.getNumeroComprobante(), c.getFechaCompra(), c.getMoneda(),
                c.getTipoCambio(), c.getAlmacen().getIdAlmacen(), c.getAlmacen().getNombre(), c.getEstado().name(),
                c.getObservacion(), c.getUsuario().getEmail(), c.getFechaRegistro(), total, detalles);
    }

    private static DetalleCompraResponse toResponse(DetalleCompra d, List<String> series) {
        return new DetalleCompraResponse(d.getIdDetalleCompra(), d.getProducto().getIdProducto(),
                d.getProducto().getSku(), d.getProducto().getNombre(), d.getCantidad(), d.getCostoUnitario(),
                d.getSubtotal(), series);
    }
}
