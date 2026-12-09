package pe.edu.inventech.mapper;

import pe.edu.inventech.dto.*;
import pe.edu.inventech.model.*;

import java.util.List;
import java.util.Map;

/** Conversión a DTO de salidas, devoluciones, traslados y movimientos del kardex. */
public final class OperacionMapper {

    private OperacionMapper() {
    }

    public static SalidaResumenResponse toResumen(Salida s, Long totalUnidades) {
        return new SalidaResumenResponse(s.getIdSalida(), s.getFechaSalida(), s.getTipo().name(),
                s.getAlmacen().getNombre(), s.getDocumentoReferencia(), s.getDestinatario(), totalUnidades,
                s.getEstado().name(), s.getUsuario().getEmail());
    }

    /** devuelto: cantidad devuelta por id de detalle. */
    public static SalidaResponse toResponse(Salida s, Map<Integer, Long> devuelto) {
        List<DetalleSalidaResponse> detalles = s.getDetalles().stream()
                .map(d -> new DetalleSalidaResponse(d.getIdDetalleSalida(), d.getProducto().getIdProducto(),
                        d.getProducto().getSku(), d.getProducto().getNombre(),
                        d.getUnidad() == null ? null : d.getUnidad().getIdUnidad(),
                        d.getUnidad() == null ? null : d.getUnidad().getNumeroSerie(),
                        d.getCantidad(), devuelto.getOrDefault(d.getIdDetalleSalida(), 0L)))
                .toList();
        return new SalidaResponse(s.getIdSalida(), s.getTipo().name(), s.getAlmacen().getIdAlmacen(),
                s.getAlmacen().getNombre(), s.getDocumentoReferencia(), s.getDestinatario(), s.getFechaSalida(),
                s.getEstado().name(), s.getObservacion(), s.getUsuario().getEmail(), detalles);
    }

    public static DevolucionResponse toResponse(Devolucion d) {
        DetalleSalida ds = d.getDetalleSalida();
        return new DevolucionResponse(d.getIdDevolucion(), ds.getSalida().getIdSalida(), ds.getIdDetalleSalida(),
                ds.getProducto().getSku(), ds.getProducto().getNombre(),
                ds.getUnidad() == null ? null : ds.getUnidad().getNumeroSerie(),
                d.getCantidad(), d.getMotivo(), d.getDestino().name(), d.getAlmacen().getNombre(), d.getFecha(),
                d.getUsuario().getEmail());
    }

    public static TrasladoResumenResponse toResumen(Traslado t, Long totalUnidades) {
        return new TrasladoResumenResponse(t.getIdTraslado(), t.getFecha(), t.getAlmacenOrigen().getNombre(),
                t.getAlmacenDestino().getNombre(), totalUnidades, t.getUsuario().getEmail());
    }

    public static TrasladoResponse toResponse(Traslado t) {
        List<DetalleTrasladoResponse> detalles = t.getDetalles().stream()
                .map(d -> new DetalleTrasladoResponse(d.getIdDetalleTraslado(), d.getProducto().getIdProducto(),
                        d.getProducto().getSku(), d.getProducto().getNombre(),
                        d.getUnidad() == null ? null : d.getUnidad().getIdUnidad(),
                        d.getUnidad() == null ? null : d.getUnidad().getNumeroSerie(), d.getCantidad()))
                .toList();
        return new TrasladoResponse(t.getIdTraslado(), t.getAlmacenOrigen().getIdAlmacen(),
                t.getAlmacenOrigen().getNombre(), t.getAlmacenDestino().getIdAlmacen(),
                t.getAlmacenDestino().getNombre(), t.getFecha(), t.getObservacion(), t.getUsuario().getEmail(),
                detalles);
    }

    public static MovimientoResponse toResponse(Movimiento m) {
        return new MovimientoResponse(m.getIdMovimiento(), m.getFecha(), m.getProducto().getIdProducto(),
                m.getProducto().getSku(), m.getProducto().getNombre(), m.getAlmacen().getIdAlmacen(),
                m.getAlmacen().getNombre(), m.getTipo().name(), m.getCantidad(), m.getStockAnterior(),
                m.getStockResultante(), m.getCostoUnitario(), m.getMotivo(), documento(m),
                m.getUnidad() == null ? null : m.getUnidad().getNumeroSerie(), m.getUsuario().getEmail());
    }

    private static String documento(Movimiento m) {
        if (m.getIdCompra() != null) {
            return "Compra #" + m.getIdCompra();
        }
        if (m.getIdSalida() != null) {
            return "Salida #" + m.getIdSalida();
        }
        if (m.getIdDevolucion() != null) {
            return "Devolución #" + m.getIdDevolucion();
        }
        if (m.getIdTraslado() != null) {
            return "Traslado #" + m.getIdTraslado();
        }
        return "Ajuste";
    }
}
