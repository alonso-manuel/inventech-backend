package pe.edu.inventech.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.inventech.dto.*;
import pe.edu.inventech.exception.RecursoNoEncontradoException;
import pe.edu.inventech.exception.ReglaNegocioException;
import pe.edu.inventech.mapper.CompraMapper;
import pe.edu.inventech.model.*;
import pe.edu.inventech.repository.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Registro y anulación de compras. Cada operación es UNA transacción: cabecera, detalle,
 * unidades con serie, stock y kardex se guardan juntos o no se guarda nada (rollback).
 */
@Service
@Transactional(readOnly = true)
public class CompraService {

    private final CompraRepository compraRepository;
    private final ProveedorRepository proveedorRepository;
    private final TipoComprobanteRepository tipoComprobanteRepository;
    private final AlmacenRepository almacenRepository;
    private final ProductoRepository productoRepository;
    private final UnidadSerieRepository unidadSerieRepository;
    private final UsuarioRepository usuarioRepository;
    private final StockService stockService;
    private final AuditoriaService auditoriaService;

    public CompraService(CompraRepository compraRepository, ProveedorRepository proveedorRepository,
                         TipoComprobanteRepository tipoComprobanteRepository, AlmacenRepository almacenRepository,
                         ProductoRepository productoRepository, UnidadSerieRepository unidadSerieRepository,
                         UsuarioRepository usuarioRepository, StockService stockService,
                         AuditoriaService auditoriaService) {
        this.compraRepository = compraRepository;
        this.proveedorRepository = proveedorRepository;
        this.tipoComprobanteRepository = tipoComprobanteRepository;
        this.almacenRepository = almacenRepository;
        this.productoRepository = productoRepository;
        this.unidadSerieRepository = unidadSerieRepository;
        this.usuarioRepository = usuarioRepository;
        this.stockService = stockService;
        this.auditoriaService = auditoriaService;
    }

    // ------------------------------------------------------------------ consultas

    public PaginaResponse<CompraResumenResponse> buscar(Integer idProveedor, String estado, LocalDate desde,
                                                        LocalDate hasta, int pagina, int tamanio) {
        EstadoCompra filtroEstado = null;
        if (estado != null && !estado.isBlank()) {
            try {
                filtroEstado = EstadoCompra.valueOf(estado.trim().toUpperCase());
            } catch (IllegalArgumentException ex) {
                throw new ReglaNegocioException("Estado inválido: " + estado, HttpStatus.BAD_REQUEST);
            }
        }
        var page = compraRepository.buscar(idProveedor, filtroEstado, desde, hasta,
                PageRequest.of(pagina, tamanio, Sort.by(Sort.Direction.DESC, "fechaCompra", "idCompra")));

        List<Integer> ids = page.getContent().stream().map(Compra::getIdCompra).toList();
        Map<Integer, BigDecimal> totales = new HashMap<>();
        if (!ids.isEmpty()) {
            for (Object[] fila : compraRepository.totales(ids)) {
                totales.put((Integer) fila[0], (BigDecimal) fila[1]);
            }
        }
        return PaginaResponse.de(page.map(c ->
                CompraMapper.toResumen(c, totales.getOrDefault(c.getIdCompra(), BigDecimal.ZERO))));
    }

    public CompraResponse obtener(Integer id) {
        return toResponse(buscarDetalle(id));
    }

    // ------------------------------------------------------------------ registrar

    @Transactional
    public CompraResponse registrar(CompraRequest request, Integer idUsuario) {
        // 1. Cabecera: validaciones
        Proveedor proveedor = proveedorRepository.findById(request.idProveedor())
                .orElseThrow(() -> new RecursoNoEncontradoException("Proveedor", request.idProveedor()));
        if (!proveedor.getActivo()) {
            throw new ReglaNegocioException("El proveedor está inactivo", HttpStatus.BAD_REQUEST);
        }
        TipoComprobante tipo = tipoComprobanteRepository.findById(request.idTipoComprobante())
                .orElseThrow(() -> new RecursoNoEncontradoException("Tipo de comprobante", request.idTipoComprobante()));
        Almacen almacen = almacenRepository.findById(request.idAlmacen())
                .orElseThrow(() -> new RecursoNoEncontradoException("Almacén", request.idAlmacen()));
        if (!almacen.getActivo()) {
            throw new ReglaNegocioException("El almacén está inactivo", HttpStatus.BAD_REQUEST);
        }
        String numero = Textos.limpiar(request.numeroComprobante()).toUpperCase();
        if (compraRepository.existsByProveedorIdProveedorAndTipoComprobanteIdTipoComprobanteAndNumeroComprobante(
                proveedor.getIdProveedor(), tipo.getIdTipoComprobante(), numero)) {
            throw new ReglaNegocioException("El comprobante " + numero + " de este proveedor ya fue registrado");
        }
        BigDecimal tipoCambio = validarMoneda(request.moneda(), request.tipoCambio());

        // 2. Detalle: validaciones (antes de escribir nada)
        Set<Integer> productosVistos = new HashSet<>();
        Map<DetalleCompraRequest, Producto> productos = new LinkedHashMap<>();
        Map<DetalleCompraRequest, List<String>> series = new HashMap<>();
        for (DetalleCompraRequest d : request.detalles()) {
            if (!productosVistos.add(d.idProducto())) {
                throw new ReglaNegocioException("El producto " + d.idProducto()
                        + " está repetido en la compra: use una sola línea", HttpStatus.BAD_REQUEST);
            }
            Producto producto = productoRepository.findById(d.idProducto())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Producto", d.idProducto()));
            if (!producto.getActivo()) {
                throw new ReglaNegocioException("El producto " + producto.getSku() + " está inactivo",
                        HttpStatus.BAD_REQUEST);
            }
            productos.put(d, producto);
            series.put(d, validarSeries(producto, d));
        }

        // 3. Guardar cabecera y detalle
        Compra compra = new Compra();
        compra.setProveedor(proveedor);
        compra.setTipoComprobante(tipo);
        compra.setNumeroComprobante(numero);
        compra.setFechaCompra(request.fechaCompra());
        compra.setMoneda(request.moneda());
        compra.setTipoCambio(tipoCambio);
        compra.setAlmacen(almacen);
        compra.setObservacion(Textos.opcional(request.observacion()));
        compra.setUsuario(usuarioRepository.getReferenceById(idUsuario));
        Map<DetalleCompraRequest, DetalleCompra> detalles = new LinkedHashMap<>();
        productos.forEach((d, producto) -> {
            DetalleCompra detalle = new DetalleCompra();
            detalle.setProducto(producto);
            detalle.setCantidad(d.cantidad());
            detalle.setCostoUnitario(d.costoUnitario());
            compra.agregarDetalle(detalle);
            detalles.put(d, detalle);
        });
        compraRepository.save(compra);

        // 4. Unidades con serie, stock y kardex (ENTRADA_COMPRA)
        Integer idCompra = compra.getIdCompra();
        detalles.forEach((d, detalle) -> {
            Producto producto = detalle.getProducto();
            for (String serie : series.get(d)) {
                UnidadSerie u = new UnidadSerie();
                u.setProducto(producto);
                u.setNumeroSerie(serie);
                u.setAlmacen(almacen);
                u.setDetalleCompra(detalle);
                unidadSerieRepository.save(u);
            }
            stockService.registrar(producto, almacen, TipoMovimiento.ENTRADA_COMPRA, d.cantidad(),
                    costoEnSoles(d.costoUnitario(), tipoCambio), null, idUsuario, m -> m.setIdCompra(idCompra));
        });

        auditoriaService.registrarOperacion(idUsuario, AuditoriaService.CREAR, "compra", idCompra,
                "Compra registrada: " + tipo.getNombre() + " " + numero + " - " + proveedor.getRazonSocial());
        return toResponse(compra);
    }

    // ------------------------------------------------------------------ anular

    /**
     * Anula la compra: retira del stock lo que ingresó (kardex AJUSTE_NEGATIVO con el motivo)
     * y da de baja sus unidades. Solo es posible si toda la mercadería sigue disponible en el almacén.
     */
    @Transactional
    public CompraResponse anular(Integer id, AnulacionRequest request, Integer idUsuario) {
        Compra compra = buscarDetalle(id);
        if (compra.getEstado() == EstadoCompra.ANULADA) {
            throw new ReglaNegocioException("La compra ya está anulada");
        }
        Almacen almacen = compra.getAlmacen();
        List<UnidadSerie> unidades = unidadSerieRepository.listarPorCompra(id);
        for (UnidadSerie u : unidades) {
            if (u.getEstado() != EstadoUnidad.DISPONIBLE
                    || !u.getAlmacen().getIdAlmacen().equals(almacen.getIdAlmacen())) {
                throw new ReglaNegocioException("No se puede anular: la unidad " + u.getNumeroSerie()
                        + " ya fue vendida, trasladada o dada de baja");
            }
        }
        String motivo = "Anulación de compra " + id + ": " + Textos.limpiar(request.motivo());
        for (DetalleCompra d : compra.getDetalles()) {
            stockService.registrar(d.getProducto(), almacen, TipoMovimiento.AJUSTE_NEGATIVO, d.getCantidad(),
                    costoEnSoles(d.getCostoUnitario(), compra.getTipoCambio()), motivo, idUsuario,
                    m -> m.setIdCompra(id));
        }
        unidades.forEach(u -> u.setEstado(EstadoUnidad.BAJA));
        compra.setEstado(EstadoCompra.ANULADA);

        auditoriaService.registrarOperacion(idUsuario, AuditoriaService.ANULAR, "compra", id, motivo);
        return toResponse(compra);
    }

    // ------------------------------------------------------------------ privados

    private Compra buscarDetalle(Integer id) {
        return compraRepository.buscarDetalle(id).orElseThrow(() -> new RecursoNoEncontradoException("Compra", id));
    }

    private CompraResponse toResponse(Compra compra) {
        Map<Integer, List<String>> seriesPorDetalle = unidadSerieRepository.listarPorCompra(compra.getIdCompra())
                .stream().collect(Collectors.groupingBy(u -> u.getDetalleCompra().getIdDetalleCompra(),
                        Collectors.mapping(UnidadSerie::getNumeroSerie, Collectors.toList())));
        return CompraMapper.toResponse(compra, seriesPorDetalle);
    }

    /** PEN: sin tipo de cambio. USD: tipo de cambio obligatorio (igual que el CHECK de la BD). */
    private BigDecimal validarMoneda(String moneda, BigDecimal tipoCambio) {
        if ("USD".equals(moneda)) {
            if (tipoCambio == null) {
                throw new ReglaNegocioException("El tipo de cambio es obligatorio para compras en USD",
                        HttpStatus.BAD_REQUEST);
            }
            return tipoCambio;
        }
        return null;   // en PEN el tipo de cambio se ignora
    }

    /**
     * Producto con serie: exactamente "cantidad" series, sin repetir y que no existan en la BD.
     * Producto sin serie: no debe traer series. Devuelve las series normalizadas (MAYÚSCULAS, sin espacios).
     */
    private List<String> validarSeries(Producto producto, DetalleCompraRequest d) {
        List<String> recibidas = d.series() == null ? List.of()
                : d.series().stream().map(s -> s.trim().toUpperCase()).toList();
        if (!Boolean.TRUE.equals(producto.getControlaSerie())) {
            if (!recibidas.isEmpty()) {
                throw new ReglaNegocioException("El producto " + producto.getSku()
                        + " no controla número de serie: no envíe series", HttpStatus.BAD_REQUEST);
            }
            return List.of();
        }
        if (recibidas.size() != d.cantidad()) {
            throw new ReglaNegocioException("El producto " + producto.getSku() + " requiere " + d.cantidad()
                    + " números de serie y se enviaron " + recibidas.size(), HttpStatus.BAD_REQUEST);
        }
        Set<String> unicas = new LinkedHashSet<>(recibidas);
        if (unicas.size() != recibidas.size()) {
            throw new ReglaNegocioException("Hay números de serie repetidos en el producto " + producto.getSku(),
                    HttpStatus.BAD_REQUEST);
        }
        List<String> existentes = unidadSerieRepository.seriesExistentes(producto.getIdProducto(), unicas);
        if (!existentes.isEmpty()) {
            throw new ReglaNegocioException("Las series " + existentes + " del producto " + producto.getSku()
                    + " ya están registradas");
        }
        return recibidas;
    }

    /** El kardex guarda el costo en soles: si la compra es en USD se multiplica por el tipo de cambio. */
    private BigDecimal costoEnSoles(BigDecimal costo, BigDecimal tipoCambio) {
        BigDecimal valor = tipoCambio == null ? costo : costo.multiply(tipoCambio);
        return valor.setScale(2, RoundingMode.HALF_UP);
    }
}
