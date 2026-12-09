package pe.edu.inventech.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.inventech.dto.*;
import pe.edu.inventech.exception.RecursoNoEncontradoException;
import pe.edu.inventech.exception.ReglaNegocioException;
import pe.edu.inventech.mapper.OperacionMapper;
import pe.edu.inventech.model.*;
import pe.edu.inventech.repository.DevolucionRepository;
import pe.edu.inventech.repository.SalidaRepository;
import pe.edu.inventech.repository.UsuarioRepository;

import java.time.LocalDate;
import java.util.*;

/**
 * Salidas de mercadería (venta, despacho, armado). Cada operación es una sola transacción:
 * salida, detalle, estado de las unidades, stock y kardex se guardan juntos o no se guarda nada.
 */
@Service
@Transactional(readOnly = true)
public class SalidaService {

    private final SalidaRepository salidaRepository;
    private final DevolucionRepository devolucionRepository;
    private final UsuarioRepository usuarioRepository;
    private final UnidadService unidadService;
    private final StockService stockService;
    private final AuditoriaService auditoriaService;

    public SalidaService(SalidaRepository salidaRepository, DevolucionRepository devolucionRepository,
                         UsuarioRepository usuarioRepository, UnidadService unidadService,
                         StockService stockService, AuditoriaService auditoriaService) {
        this.salidaRepository = salidaRepository;
        this.devolucionRepository = devolucionRepository;
        this.usuarioRepository = usuarioRepository;
        this.unidadService = unidadService;
        this.stockService = stockService;
        this.auditoriaService = auditoriaService;
    }

    public PaginaResponse<SalidaResumenResponse> buscar(String tipo, String estado, Integer idAlmacen,
                                                        LocalDate desde, LocalDate hasta, int pagina, int tamanio) {
        var page = salidaRepository.buscar(Enums.valor(TipoSalida.class, tipo, "Tipo"),
                Enums.valor(EstadoSalida.class, estado, "Estado"), idAlmacen,
                desde == null ? null : desde.atStartOfDay(), hasta == null ? null : hasta.plusDays(1).atStartOfDay(),
                PageRequest.of(pagina, tamanio, Sort.by(Sort.Direction.DESC, "fechaSalida", "idSalida")));
        List<Integer> ids = page.getContent().stream().map(Salida::getIdSalida).toList();
        Map<Integer, Long> totales = new HashMap<>();
        if (!ids.isEmpty()) {
            for (Object[] fila : salidaRepository.totalUnidades(ids)) {
                totales.put((Integer) fila[0], ((Number) fila[1]).longValue());
            }
        }
        return PaginaResponse.de(page.map(s -> OperacionMapper.toResumen(s, totales.getOrDefault(s.getIdSalida(), 0L))));
    }

    public SalidaResponse obtener(Integer id) {
        return toResponse(buscarDetalle(id));
    }

    @Transactional
    public SalidaResponse registrar(SalidaRequest request, Integer idUsuario) {
        Almacen almacen = unidadService.almacenActivo(request.idAlmacen());
        unidadService.validarSinRepetidos(request.detalles());

        Salida salida = new Salida();
        salida.setTipo(TipoSalida.valueOf(request.tipo()));
        salida.setAlmacen(almacen);
        salida.setDocumentoReferencia(Textos.opcional(request.documentoReferencia()));
        salida.setDestinatario(Textos.opcional(request.destinatario()));
        salida.setObservacion(Textos.opcional(request.observacion()));
        salida.setUsuario(usuarioRepository.getReferenceById(idUsuario));

        // Validar todas las líneas antes de escribir
        Map<LineaMovimientoRequest, Producto> productos = new LinkedHashMap<>();
        Map<LineaMovimientoRequest, List<UnidadSerie>> unidades = new HashMap<>();
        for (LineaMovimientoRequest l : request.detalles()) {
            Producto p = unidadService.producto(l.idProducto());
            productos.put(l, p);
            unidades.put(l, unidadService.seleccionar(p, almacen, l.cantidad(), l.idsUnidades()));
        }

        // Detalle: una fila por unidad con serie, o una fila con la cantidad si no tiene serie
        productos.forEach((l, p) -> {
            List<UnidadSerie> lista = unidades.get(l);
            if (lista.isEmpty()) {
                salida.agregarDetalle(detalle(p, null, l.cantidad()));
            } else {
                for (UnidadSerie u : lista) {
                    salida.agregarDetalle(detalle(p, u, 1));
                    u.setEstado(EstadoUnidad.VENDIDO);   // la unidad ya no está en el almacén
                }
            }
        });
        salidaRepository.save(salida);

        // Stock y kardex (SALIDA); si no alcanza, StockService lanza 409 y se revierte todo
        Integer idSalida = salida.getIdSalida();
        productos.forEach((l, p) -> stockService.registrar(p, almacen, TipoMovimiento.SALIDA, l.cantidad(),
                null, null, idUsuario, m -> m.setIdSalida(idSalida)));

        auditoriaService.registrarOperacion(idUsuario, AuditoriaService.CREAR, "salida", idSalida,
                "Salida " + salida.getTipo() + " desde " + almacen.getNombre());
        return toResponse(salida);
    }

    /** Anula la salida: devuelve el stock (AJUSTE_POSITIVO con motivo) y las unidades vuelven a DISPONIBLE. */
    @Transactional
    public SalidaResponse anular(Integer id, AnulacionRequest request, Integer idUsuario) {
        Salida salida = buscarDetalle(id);
        if (salida.getEstado() == EstadoSalida.ANULADA) {
            throw new ReglaNegocioException("La salida ya está anulada");
        }
        if (devolucionRepository.existsByDetalleSalidaSalidaIdSalida(id)) {
            throw new ReglaNegocioException("La salida tiene devoluciones registradas y no se puede anular");
        }
        String motivo = "Anulación de salida " + id + ": " + Textos.limpiar(request.motivo());
        Map<Producto, Integer> cantidades = new LinkedHashMap<>();
        for (DetalleSalida d : salida.getDetalles()) {
            cantidades.merge(d.getProducto(), d.getCantidad(), Integer::sum);
            if (d.getUnidad() != null) {
                d.getUnidad().setEstado(EstadoUnidad.DISPONIBLE);
            }
        }
        cantidades.forEach((p, cantidad) -> stockService.registrar(p, salida.getAlmacen(),
                TipoMovimiento.AJUSTE_POSITIVO, cantidad, null, motivo, idUsuario, m -> m.setIdSalida(id)));
        salida.setEstado(EstadoSalida.ANULADA);

        auditoriaService.registrarOperacion(idUsuario, AuditoriaService.ANULAR, "salida", id, motivo);
        return toResponse(salida);
    }

    private DetalleSalida detalle(Producto p, UnidadSerie u, int cantidad) {
        DetalleSalida d = new DetalleSalida();
        d.setProducto(p);
        d.setUnidad(u);
        d.setCantidad(cantidad);
        return d;
    }

    private Salida buscarDetalle(Integer id) {
        return salidaRepository.buscarDetalle(id).orElseThrow(() -> new RecursoNoEncontradoException("Salida", id));
    }

    private SalidaResponse toResponse(Salida s) {
        Map<Integer, Long> devuelto = new HashMap<>();
        if (s.getIdSalida() != null) {
            for (Object[] fila : devolucionRepository.devueltoPorLinea(s.getIdSalida())) {
                devuelto.put((Integer) fila[0], ((Number) fila[1]).longValue());
            }
        }
        return OperacionMapper.toResponse(s, devuelto);
    }
}
