package pe.edu.inventech.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.inventech.dto.*;
import pe.edu.inventech.exception.RecursoNoEncontradoException;
import pe.edu.inventech.exception.ReglaNegocioException;
import pe.edu.inventech.mapper.OperacionMapper;
import pe.edu.inventech.model.*;
import pe.edu.inventech.repository.TrasladoRepository;
import pe.edu.inventech.repository.UsuarioRepository;

import java.time.LocalDate;
import java.util.*;

/**
 * Traslados entre almacenes: resta en el origen (TRASLADO_SALIDA), suma en el destino
 * (TRASLADO_ENTRADA) y cambia la ubicación de las unidades. Todo en una sola transacción.
 */
@Service
@Transactional(readOnly = true)
public class TrasladoService {

    private final TrasladoRepository trasladoRepository;
    private final UsuarioRepository usuarioRepository;
    private final UnidadService unidadService;
    private final StockService stockService;
    private final AuditoriaService auditoriaService;

    public TrasladoService(TrasladoRepository trasladoRepository, UsuarioRepository usuarioRepository,
                           UnidadService unidadService, StockService stockService,
                           AuditoriaService auditoriaService) {
        this.trasladoRepository = trasladoRepository;
        this.usuarioRepository = usuarioRepository;
        this.unidadService = unidadService;
        this.stockService = stockService;
        this.auditoriaService = auditoriaService;
    }

    public PaginaResponse<TrasladoResumenResponse> buscar(Integer idAlmacen, LocalDate desde, LocalDate hasta,
                                                          int pagina, int tamanio) {
        var page = trasladoRepository.buscar(idAlmacen, desde == null ? null : desde.atStartOfDay(),
                hasta == null ? null : hasta.plusDays(1).atStartOfDay(),
                PageRequest.of(pagina, tamanio, Sort.by(Sort.Direction.DESC, "fecha", "idTraslado")));
        List<Integer> ids = page.getContent().stream().map(Traslado::getIdTraslado).toList();
        Map<Integer, Long> totales = new HashMap<>();
        if (!ids.isEmpty()) {
            for (Object[] fila : trasladoRepository.totalUnidades(ids)) {
                totales.put((Integer) fila[0], ((Number) fila[1]).longValue());
            }
        }
        return PaginaResponse.de(page.map(t ->
                OperacionMapper.toResumen(t, totales.getOrDefault(t.getIdTraslado(), 0L))));
    }

    public TrasladoResponse obtener(Integer id) {
        return OperacionMapper.toResponse(trasladoRepository.buscarDetalle(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Traslado", id)));
    }

    @Transactional
    public TrasladoResponse registrar(TrasladoRequest request, Integer idUsuario) {
        if (request.idAlmacenOrigen().equals(request.idAlmacenDestino())) {
            throw new ReglaNegocioException("El almacén de origen y el de destino deben ser distintos",
                    HttpStatus.BAD_REQUEST);
        }
        Almacen origen = unidadService.almacenActivo(request.idAlmacenOrigen());
        Almacen destino = unidadService.almacenActivo(request.idAlmacenDestino());
        unidadService.validarSinRepetidos(request.detalles());

        Map<LineaMovimientoRequest, Producto> productos = new LinkedHashMap<>();
        Map<LineaMovimientoRequest, List<UnidadSerie>> unidades = new HashMap<>();
        for (LineaMovimientoRequest l : request.detalles()) {
            Producto p = unidadService.producto(l.idProducto());
            productos.put(l, p);
            unidades.put(l, unidadService.seleccionar(p, origen, l.cantidad(), l.idsUnidades()));
        }

        Traslado t = new Traslado();
        t.setAlmacenOrigen(origen);
        t.setAlmacenDestino(destino);
        t.setObservacion(Textos.opcional(request.observacion()));
        t.setUsuario(usuarioRepository.getReferenceById(idUsuario));
        productos.forEach((l, p) -> {
            List<UnidadSerie> lista = unidades.get(l);
            if (lista.isEmpty()) {
                t.agregarDetalle(detalle(p, null, l.cantidad()));
            } else {
                for (UnidadSerie u : lista) {
                    t.agregarDetalle(detalle(p, u, 1));
                    u.setAlmacen(destino);   // la unidad cambia de ubicación
                }
            }
        });
        trasladoRepository.save(t);

        Integer idTraslado = t.getIdTraslado();
        productos.forEach((l, p) -> {
            stockService.registrar(p, origen, TipoMovimiento.TRASLADO_SALIDA, l.cantidad(), null, null, idUsuario,
                    m -> m.setIdTraslado(idTraslado));
            stockService.registrar(p, destino, TipoMovimiento.TRASLADO_ENTRADA, l.cantidad(), null, null, idUsuario,
                    m -> m.setIdTraslado(idTraslado));
        });

        auditoriaService.registrarOperacion(idUsuario, AuditoriaService.CREAR, "traslado", idTraslado,
                "Traslado de " + origen.getNombre() + " a " + destino.getNombre());
        return OperacionMapper.toResponse(t);
    }

    private DetalleTraslado detalle(Producto p, UnidadSerie u, int cantidad) {
        DetalleTraslado d = new DetalleTraslado();
        d.setProducto(p);
        d.setUnidad(u);
        d.setCantidad(cantidad);
        return d;
    }
}
