package pe.edu.inventech.mapper;

import pe.edu.inventech.dto.AlmacenResponse;
import pe.edu.inventech.dto.InventarioResponse;
import pe.edu.inventech.dto.ProveedorResponse;
import pe.edu.inventech.dto.TipoComprobanteResponse;
import pe.edu.inventech.dto.UnidadSerieResponse;
import pe.edu.inventech.model.*;

/** Conversión a DTO de almacenes, proveedores, inventario y unidades. */
public final class AlmacenMapper {

    private AlmacenMapper() {
    }

    public static AlmacenResponse toResponse(Almacen a) {
        return new AlmacenResponse(a.getIdAlmacen(), a.getNombre(), a.getDireccion(), a.getActivo());
    }

    public static ProveedorResponse toResponse(Proveedor p) {
        return new ProveedorResponse(p.getIdProveedor(), p.getRuc(), p.getRazonSocial(), p.getNombreComercial(),
                p.getTelefono(), p.getEmail(), p.getDireccion(), p.getActivo());
    }

    public static TipoComprobanteResponse toResponse(TipoComprobante t) {
        return new TipoComprobanteResponse(t.getIdTipoComprobante(), t.getNombre());
    }

    public static InventarioResponse toResponse(Inventario i) {
        return new InventarioResponse(i.getIdInventario(), i.getProducto().getIdProducto(),
                i.getProducto().getSku(), i.getProducto().getNombre(), i.getAlmacen().getIdAlmacen(),
                i.getAlmacen().getNombre(), i.getStock(), i.getProducto().getStockMinimo(),
                i.getFechaActualizacion());
    }

    public static UnidadSerieResponse toResponse(UnidadSerie u) {
        Integer idCompra = u.getDetalleCompra() == null ? null : u.getDetalleCompra().getCompra().getIdCompra();
        return new UnidadSerieResponse(u.getIdUnidad(), u.getProducto().getIdProducto(), u.getProducto().getSku(),
                u.getProducto().getNombre(), u.getNumeroSerie(), u.getAlmacen().getIdAlmacen(),
                u.getAlmacen().getNombre(), u.getEstado().name(), u.getFechaIngreso(), idCompra);
    }
}
