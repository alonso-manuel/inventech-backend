package pe.edu.inventech.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.inventech.service.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;
import static pe.edu.inventech.service.DocumentoReporte.todas;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
public class ReporteController {
    private final ProductoService producto;
    private final InventarioService inventario;
    private final CompraService compra;
    private final SalidaService salida;
    private final TrasladoService traslado;
    private final DevolucionService devolucion;
    private final ProveedorService proveedor;
    private final AuditoriaService auditoria;
    private final KardexService kardex;

    @GetMapping("/productos/{formato:excel|pdf}")
    public ResponseEntity<byte[]> productos(@PathVariable String formato,
            @RequestParam(required = false) String texto,
            @RequestParam(required = false) Integer idCategoria,
            @RequestParam(required = false) Integer idSubcategoria,
            @RequestParam(required = false) Integer idMarca,
            @RequestParam(required = false) Boolean activo) throws IOException {
        var doc = new DocumentoReporte("Productos", String.join("  ",
                texto == null ? "" : "texto: " + texto,
                idCategoria == null ? "" : "idCategoria: " + idCategoria,
                idSubcategoria == null ? "" : "idSubcategoria: " + idSubcategoria,
                idMarca == null ? "" : "idMarca: " + idMarca,
                activo == null ? "" : "activo: " + activo));
        var datos = todas(p -> producto.buscar(texto, idCategoria, idSubcategoria, idMarca, activo, p, 100));
        var tabla = doc.tabla("Productos", "SKU|Producto|Categoría|Subcategoría|Marca|Modelo|Precio US$|Mínimo|Activo");
        for (var r : datos) {
            tabla.fila(r.sku(), r.nombre(), r.categoria(), r.subcategoria(), r.marca(), r.modelo(), r.precioReferenciaUsd(), r.stockMinimo(), r.activo());
        }
        return doc.descargar(formato);
    }

    @GetMapping("/inventario/{formato:excel|pdf}")
    public ResponseEntity<byte[]> inventario(@PathVariable String formato,
            @RequestParam(required = false) Integer idAlmacen,
            @RequestParam(required = false) Integer idProducto,
            @RequestParam(required = false) String texto,
            @RequestParam(defaultValue = "false") boolean soloConStock) throws IOException {
        var doc = new DocumentoReporte("Stock", String.join("  ",
                idAlmacen == null ? "" : "idAlmacen: " + idAlmacen,
                idProducto == null ? "" : "idProducto: " + idProducto,
                texto == null ? "" : "texto: " + texto,
                "soloConStock: " + soloConStock));
        var datos = todas(p -> inventario.buscar(idAlmacen, idProducto, texto, soloConStock, p, 100));
        var tabla = doc.tabla("Stock", "SKU|Producto|Almacén|Stock|Mínimo|Actualizado");
        for (var r : datos) {
            tabla.fila(r.sku(), r.producto(), r.almacen(), r.stock(), r.stockMinimo(), r.fechaActualizacion());
        }
        if ("excel".equals(formato)) {
            var resumen = doc.tabla("Resumen", "Almacén|Unidades");
            var totales = new TreeMap<String,Long>();
            var skus = new TreeMap<String,Map<String,Long>>();
            for (var r : datos) {
                totales.merge(r.almacen(), r.stock().longValue(), Long::sum);
                skus.computeIfAbsent(r.sku(), k -> new TreeMap<>()).merge(r.almacen(), r.stock().longValue(), Long::sum);
            }
            totales.forEach((k,v) -> resumen.fila(k,v));
            resumen.fila("Total", totales.values().stream().mapToLong(Long::longValue).sum());
            var columnas = new ArrayList<String>();
            columnas.add("SKU");
            columnas.addAll(totales.keySet());
            columnas.add("Total");
            var consolidado = doc.tabla("Consolidado", columnas.toArray(String[]::new));
            skus.forEach((sku, mapa) -> {
                var fila = new ArrayList<Object>();
                fila.add(sku);
                for (var nombre : totales.keySet()) fila.add(mapa.getOrDefault(nombre, 0L));
                fila.add(mapa.values().stream().mapToLong(Long::longValue).sum());
                consolidado.fila(fila.toArray());
            });
            var bajo = doc.tabla("Stock bajo por almacén", "SKU|Producto|Almacén|Stock|Mínimo");
            for (var r : datos) if (r.stock() <= r.stockMinimo())
                bajo.fila(r.sku(),r.producto(),r.almacen(),r.stock(),r.stockMinimo());
        }
        return doc.descargar(formato);
    }

    @GetMapping("/alertas/{formato:excel|pdf}")
    public ResponseEntity<byte[]> alertas(@PathVariable String formato) throws IOException {
        var doc = new DocumentoReporte("Alertas", "Todos los almacenes");
        var tabla = doc.tabla("Stock bajo global", "SKU|Producto|Stock total|Mínimo");
        for (var r : inventario.alertas()) tabla.fila(r.sku(), r.producto(), r.stockTotal(), r.stockMinimo());
        return doc.descargar(formato);
    }

    @GetMapping("/unidades/{formato:excel}")
    public ResponseEntity<byte[]> unidades(@PathVariable String formato,
            @RequestParam(required = false) Integer idProducto,
            @RequestParam(required = false) Integer idAlmacen,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) String serie) throws IOException {
        var doc = new DocumentoReporte("Unidades", String.join("  ",
                idProducto == null ? "" : "idProducto: " + idProducto,
                idAlmacen == null ? "" : "idAlmacen: " + idAlmacen,
                estado == null ? "" : "estado: " + estado,
                serie == null ? "" : "serie: " + serie));
        var datos = todas(p -> inventario.buscarUnidades(idProducto, idAlmacen, estado, serie, p, 100));
        var tabla = doc.tabla("Unidades", "Serie|SKU|Producto|Almacén|Estado|Ingreso|Compra");
        for (var r : datos) {
            tabla.fila(r.numeroSerie(), r.sku(), r.producto(), r.almacen(), r.estado(), r.fechaIngreso(), r.idCompra());
        }
        return doc.descargar(formato);
    }

    @GetMapping("/compras/{formato:excel|pdf}")
    public ResponseEntity<byte[]> compras(@PathVariable String formato,
            @RequestParam(required = false) Integer idProveedor,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) LocalDate desde,
            @RequestParam(required = false) LocalDate hasta) throws IOException {
        var doc = new DocumentoReporte("Compras", String.join("  ",
                idProveedor == null ? "" : "idProveedor: " + idProveedor,
                estado == null ? "" : "estado: " + estado,
                desde == null ? "" : "desde: " + desde,
                hasta == null ? "" : "hasta: " + hasta));
        var datos = todas(p -> compra.buscar(idProveedor, estado, desde, hasta, p, 100));
        var tabla = doc.tabla("Compras", "N.º|Fecha|RUC|Proveedor|Tipo|Comprobante|Moneda|Total|Almacén|Estado|Usuario");
        for (var r : datos) {
            tabla.fila(r.idCompra(), r.fechaCompra(), r.rucProveedor(), r.proveedor(), r.tipoComprobante(), r.numeroComprobante(), r.moneda(), r.total(), r.almacen(), r.estado(), r.usuario());
        }
        if ("excel".equals(formato)) {
            var detalle = doc.tabla("Detalle", "Compra|Estado|SKU|Producto|Cantidad|Moneda|Costo|Subtotal");
            var totales = new TreeMap<String,java.math.BigDecimal>();
            for (var r : datos) {
                if ("REGISTRADA".equals(r.estado())) totales.merge(r.moneda(), r.total(), java.math.BigDecimal::add);
                for (var d : compra.obtener(r.idCompra()).detalles())
                    detalle.fila(r.idCompra(),r.estado(),d.sku(),d.producto(),d.cantidad(),r.moneda(),d.costoUnitario(),d.subtotal());
            }
            var resumen = doc.tabla("Totales", "Moneda|Total registrado");
            totales.forEach((k,v) -> resumen.fila(k,v));
        }
        return doc.descargar(formato);
    }

    @GetMapping("/compras/{id}/pdf")
    public ResponseEntity<byte[]> compraPdf(@PathVariable Integer id) throws IOException {
        var r = compra.obtener(id);
        var doc = new DocumentoReporte("Compra " + id, "Documento interno    " + Objects.toString(r.observacion(), ""));
        doc.tabla("Datos de la operación", "N.º|Fecha|RUC|Proveedor|Tipo|Comprobante|Moneda|Total|Almacén|Estado|Usuario").fila(
                r.idCompra(), r.fechaCompra(), r.rucProveedor(), r.proveedor(), r.tipoComprobante(), r.numeroComprobante(), r.moneda(), r.total(), r.almacen(), r.estado(), r.usuario());
        var lineas = doc.tabla("Detalle", "SKU|Producto|Cantidad|Costo|Subtotal|Series");
        for (var d : r.detalles())
            lineas.fila(d.sku(), d.producto(), d.cantidad(), d.costoUnitario(), d.subtotal(), d.series() == null ? "" : String.join(", ", d.series()));
        return doc.descargar("pdf");
    }

    @GetMapping("/salidas/{formato:excel|pdf}")
    public ResponseEntity<byte[]> salidas(@PathVariable String formato,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) Integer idAlmacen,
            @RequestParam(required = false) LocalDate desde,
            @RequestParam(required = false) LocalDate hasta) throws IOException {
        var doc = new DocumentoReporte("Salidas", String.join("  ",
                tipo == null ? "" : "tipo: " + tipo,
                estado == null ? "" : "estado: " + estado,
                idAlmacen == null ? "" : "idAlmacen: " + idAlmacen,
                desde == null ? "" : "desde: " + desde,
                hasta == null ? "" : "hasta: " + hasta));
        var datos = todas(p -> salida.buscar(tipo, estado, idAlmacen, desde, hasta, p, 100));
        var tabla = doc.tabla("Salidas", "N.º|Fecha|Tipo|Almacén|Documento|Destinatario|Unidades|Estado|Usuario");
        for (var r : datos) {
            tabla.fila(r.idSalida(), r.fechaSalida(), r.tipo(), r.almacen(), r.documentoReferencia(), r.destinatario(), r.totalUnidades(), r.estado(), r.usuario());
        }
        return doc.descargar(formato);
    }

    @GetMapping("/salidas/{id}/pdf")
    public ResponseEntity<byte[]> salidaPdf(@PathVariable Integer id) throws IOException {
        var r = salida.obtener(id);
        var doc = new DocumentoReporte("Salida " + id, "Documento interno    " + Objects.toString(r.observacion(), ""));
        doc.tabla("Datos de la operación", "N.º|Fecha|Tipo|Almacén|Documento|Destinatario|Unidades|Estado|Usuario").fila(
                r.idSalida(), r.fechaSalida(), r.tipo(), r.almacen(), r.documentoReferencia(), r.destinatario(), r.detalles().stream().mapToInt(d -> d.cantidad()).sum(), r.estado(), r.usuario());
        var lineas = doc.tabla("Detalle", "SKU|Producto|Cantidad|Serie");
        for (var d : r.detalles())
            lineas.fila(d.sku(), d.producto(), d.cantidad(), d.numeroSerie());
        return doc.descargar("pdf");
    }

    @GetMapping("/traslados/{formato:excel|pdf}")
    public ResponseEntity<byte[]> traslados(@PathVariable String formato,
            @RequestParam(required = false) Integer idAlmacen,
            @RequestParam(required = false) LocalDate desde,
            @RequestParam(required = false) LocalDate hasta) throws IOException {
        var doc = new DocumentoReporte("Traslados", String.join("  ",
                idAlmacen == null ? "" : "idAlmacen: " + idAlmacen,
                desde == null ? "" : "desde: " + desde,
                hasta == null ? "" : "hasta: " + hasta));
        var datos = todas(p -> traslado.buscar(idAlmacen, desde, hasta, p, 100));
        var tabla = doc.tabla("Traslados", "N.º|Fecha|Origen|Destino|Unidades|Usuario");
        for (var r : datos) {
            tabla.fila(r.idTraslado(), r.fecha(), r.almacenOrigen(), r.almacenDestino(), r.totalUnidades(), r.usuario());
        }
        return doc.descargar(formato);
    }

    @GetMapping("/traslados/{id}/pdf")
    public ResponseEntity<byte[]> trasladoPdf(@PathVariable Integer id) throws IOException {
        var r = traslado.obtener(id);
        var doc = new DocumentoReporte("Traslado " + id, "Documento interno    " + Objects.toString(r.observacion(), ""));
        doc.tabla("Datos de la operación", "N.º|Fecha|Origen|Destino|Unidades|Usuario").fila(
                r.idTraslado(), r.fecha(), r.almacenOrigen(), r.almacenDestino(), r.detalles().stream().mapToInt(d -> d.cantidad()).sum(), r.usuario());
        var lineas = doc.tabla("Detalle", "SKU|Producto|Cantidad|Serie");
        for (var d : r.detalles())
            lineas.fila(d.sku(), d.producto(), d.cantidad(), d.numeroSerie());
        return doc.descargar("pdf");
    }

    @GetMapping("/devoluciones/{formato:excel|pdf}")
    public ResponseEntity<byte[]> devoluciones(@PathVariable String formato,
            @RequestParam(required = false) LocalDate desde,
            @RequestParam(required = false) LocalDate hasta) throws IOException {
        var doc = new DocumentoReporte("Devoluciones", String.join("  ",
                desde == null ? "" : "desde: " + desde,
                hasta == null ? "" : "hasta: " + hasta));
        var datos = todas(p -> devolucion.buscar(desde, hasta, p, 100));
        var tabla = doc.tabla("Devoluciones", "N.º|Fecha|Salida|SKU|Producto|Serie|Cant.|Destino|Almacén|Motivo|Usuario");
        for (var r : datos) {
            tabla.fila(r.idDevolucion(), r.fecha(), r.idSalida(), r.sku(), r.producto(), r.numeroSerie(), r.cantidad(), r.destino(), r.almacen(), r.motivo(), r.usuario());
        }
        return doc.descargar(formato);
    }

    @GetMapping("/proveedores/{formato:excel}")
    public ResponseEntity<byte[]> proveedores(@PathVariable String formato,
            @RequestParam(required = false) String texto) throws IOException {
        var doc = new DocumentoReporte("Proveedores", String.join("  ",
                texto == null ? "" : "texto: " + texto));
        var datos = proveedor.listar(texto);
        var tabla = doc.tabla("Proveedores", "RUC|Razón social|Nombre comercial|Teléfono|Correo|Dirección|Activo");
        for (var r : datos) {
            tabla.fila(r.ruc(), r.razonSocial(), r.nombreComercial(), r.telefono(), r.email(), r.direccion(), r.activo());
        }
        return doc.descargar(formato);
    }

    @PreAuthorize("hasAnyRole('ADMIN','AUDITOR')")
    @GetMapping("/auditoria/{formato:excel|pdf}")
    public ResponseEntity<byte[]> auditoria(@PathVariable String formato,
            @RequestParam(required = false) String accion,
            @RequestParam(required = false) LocalDate desde,
            @RequestParam(required = false) LocalDate hasta) throws IOException {
        var doc = new DocumentoReporte("Auditoria", String.join("  ",
                accion == null ? "" : "accion: " + accion,
                desde == null ? "" : "desde: " + desde,
                hasta == null ? "" : "hasta: " + hasta));
        var datos = todas(p -> auditoria.buscar(accion, desde, hasta, p, 100));
        var tabla = doc.tabla("Auditoria", "Fecha|Usuario|Correo del intento|Acción|Entidad|ID|Detalle|IP");
        for (var r : datos) {
            tabla.fila(r.fecha(), r.usuario(), r.emailIntento(), r.accion(), r.entidad(), r.idEntidad(), r.detalle(), r.ip());
        }
        return doc.descargar(formato);
    }

    @GetMapping("/kardex/{formato:pdf}")
    public ResponseEntity<byte[]> kardex(@PathVariable String formato,
            @RequestParam(required = false) Integer idProducto,
            @RequestParam(required = false) Integer idAlmacen,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) LocalDate desde,
            @RequestParam(required = false) LocalDate hasta) throws IOException {
        var doc = new DocumentoReporte("Kardex", String.join("  ",
                idProducto == null ? "" : "idProducto: " + idProducto,
                idAlmacen == null ? "" : "idAlmacen: " + idAlmacen,
                tipo == null ? "" : "tipo: " + tipo,
                desde == null ? "" : "desde: " + desde,
                hasta == null ? "" : "hasta: " + hasta));
        var datos = todas(p -> kardex.buscar(idProducto, idAlmacen, tipo, desde, hasta, p, 100));
        var tabla = doc.tabla("Kardex", "Fecha|SKU|Producto|Almacén|Tipo|Anterior|Entrada|Salida|Saldo|Costo S/|Documento|Motivo|Usuario");
        for (var r : datos) {
            tabla.fila(r.fecha(), r.sku(), r.producto(), r.almacen(), r.tipo(), r.stockAnterior(), r.stockResultante() > r.stockAnterior() ? r.cantidad() : null, r.stockResultante() < r.stockAnterior() ? r.cantidad() : null, r.stockResultante(), r.costoUnitario(), r.documento(), r.motivo(), r.usuario());
        }
        return doc.descargar(formato);
    }
}
