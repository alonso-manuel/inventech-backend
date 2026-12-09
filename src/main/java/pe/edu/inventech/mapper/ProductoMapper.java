package pe.edu.inventech.mapper;

import pe.edu.inventech.dto.ProductoResponse;
import pe.edu.inventech.dto.ProductoResumenResponse;
import pe.edu.inventech.dto.ValorCaracteristicaResponse;
import pe.edu.inventech.model.Producto;

import java.util.Comparator;
import java.util.List;

/** Convierte Producto a DTO (listado y detalle). */
public final class ProductoMapper {

    private ProductoMapper() {
    }

    public static ProductoResumenResponse toResumen(Producto p) {
        return new ProductoResumenResponse(
                p.getIdProducto(),
                p.getSku(),
                p.getNombre(),
                p.getSubcategoria().getCategoria().getNombre(),
                p.getSubcategoria().getNombre(),
                p.getMarca().getNombre(),
                p.getModelo(),
                p.getPrecioReferenciaUsd(),
                p.getStockMinimo(),
                p.getActivo());
    }

    public static ProductoResponse toResponse(Producto p) {
        List<ValorCaracteristicaResponse> ficha = p.getCaracteristicas().stream()
                .map(pc -> new ValorCaracteristicaResponse(
                        pc.getCaracteristica().getIdCaracteristica(),
                        pc.getCaracteristica().getNombre(),
                        pc.getValor()))
                .sorted(Comparator.comparing(ValorCaracteristicaResponse::caracteristica))
                .toList();
        return new ProductoResponse(
                p.getIdProducto(),
                p.getSku(),
                p.getNombre(),
                p.getDescripcion(),
                p.getSubcategoria().getCategoria().getIdCategoria(),
                p.getSubcategoria().getCategoria().getNombre(),
                p.getSubcategoria().getIdSubcategoria(),
                p.getSubcategoria().getNombre(),
                p.getMarca().getIdMarca(),
                p.getMarca().getNombre(),
                p.getModelo(),
                p.getNumeroParte(),
                p.getUpc(),
                p.getGarantiaMeses(),
                p.getPrecioReferenciaUsd(),
                p.getStockMinimo(),
                p.getControlaSerie(),
                p.getActivo(),
                p.getFechaCreacion(),
                ficha);
    }
}
