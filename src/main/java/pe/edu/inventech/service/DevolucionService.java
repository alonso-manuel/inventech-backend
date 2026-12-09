package pe.edu.inventech.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.inventech.dto.DevolucionRequest;
import pe.edu.inventech.dto.DevolucionResponse;
import pe.edu.inventech.dto.PaginaResponse;
import pe.edu.inventech.exception.RecursoNoEncontradoException;
import pe.edu.inventech.exception.ReglaNegocioException;
import pe.edu.inventech.mapper.OperacionMapper;
import pe.edu.inventech.model.*;
import pe.edu.inventech.repository.DetalleSalidaRepository;
import pe.edu.inventech.repository.DevolucionRepository;
import pe.edu.inventech.repository.UsuarioRepository;

import java.time.LocalDate;

/**
 * Devoluciones de clientes. REINGRESO: vuelve al stock del almacén que recibe (kardex DEVOLUCION)
 * y la unidad queda DISPONIBLE. BAJA: se registra, la unidad pasa a BAJA y el stock no cambia.
 */
@Service
@Transactional(readOnly = true)
public class DevolucionService {

    private final DevolucionRepository devolucionRepository;
    private final DetalleSalidaRepository detalleSalidaRepository;
    private final UsuarioRepository usuarioRepository;
    private final UnidadService unidadService;
    private final StockService stockService;
    private final AuditoriaService auditoriaService;

    public DevolucionService(DevolucionRepository devolucionRepository,
                             DetalleSalidaRepository detalleSalidaRepository, UsuarioRepository usuarioRepository,
                             UnidadService unidadService, StockService stockService,
                             AuditoriaService auditoriaService) {
        this.devolucionRepository = devolucionRepository;
        this.detalleSalidaRepository = detalleSalidaRepository;
        this.usuarioRepository = usuarioRepository;
        this.unidadService = unidadService;
        this.stockService = stockService;
        this.auditoriaService = auditoriaService;
    }

    public PaginaResponse<DevolucionResponse> buscar(LocalDate desde, LocalDate hasta, int pagina, int tamanio) {
        var page = devolucionRepository.buscar(desde == null ? null : desde.atStartOfDay(),
                        hasta == null ? null : hasta.plusDays(1).atStartOfDay(),
                        PageRequest.of(pagina, tamanio, Sort.by(Sort.Direction.DESC, "fecha", "idDevolucion")))
                .map(OperacionMapper::toResponse);
        return PaginaResponse.de(page);
    }

    @Transactional
    public DevolucionResponse registrar(DevolucionRequest request, Integer idUsuario) {
        DetalleSalida detalle = detalleSalidaRepository.buscarCompleto(request.idDetalleSalida())
                .orElseThrow(() -> new RecursoNoEncontradoException("Línea de salida", request.idDetalleSalida()));
        if (detalle.getSalida().getEstado() == EstadoSalida.ANULADA) {
            throw new ReglaNegocioException("La salida está anulada: no se puede registrar devoluciones");
        }
        long pendiente = detalle.getCantidad() - devolucionRepository.cantidadDevuelta(detalle.getIdDetalleSalida());
        if (request.cantidad() > pendiente) {
            throw new ReglaNegocioException(pendiente == 0
                    ? "Esta línea ya fue devuelta por completo"
                    : "Solo quedan " + pendiente + " unidades por devolver en esta línea");
        }
        Almacen almacen = unidadService.almacenActivo(request.idAlmacen());
        DestinoDevolucion destino = DestinoDevolucion.valueOf(request.destino());
        if (detalle.getUnidad() != null && request.cantidad() != 1) {
            throw new ReglaNegocioException("Una unidad con serie se devuelve de una en una", HttpStatus.BAD_REQUEST);
        }

        Devolucion dev = new Devolucion();
        dev.setDetalleSalida(detalle);
        dev.setCantidad(request.cantidad());
        dev.setMotivo(Textos.limpiar(request.motivo()));
        dev.setDestino(destino);
        dev.setAlmacen(almacen);
        dev.setUsuario(usuarioRepository.getReferenceById(idUsuario));
        devolucionRepository.save(dev);

        UnidadSerie unidad = detalle.getUnidad();
        if (destino == DestinoDevolucion.REINGRESO) {
            if (unidad != null) {
                unidad.setEstado(EstadoUnidad.DISPONIBLE);
                unidad.setAlmacen(almacen);
            }
            Integer idDev = dev.getIdDevolucion();
            stockService.registrar(detalle.getProducto(), almacen, TipoMovimiento.DEVOLUCION, request.cantidad(),
                    null, dev.getMotivo(), idUsuario, m -> {
                        m.setIdDevolucion(idDev);
                        m.setUnidad(unidad);
                    });
        } else if (unidad != null) {
            unidad.setEstado(EstadoUnidad.BAJA);
        }

        auditoriaService.registrarOperacion(idUsuario, AuditoriaService.CREAR, "devolucion", dev.getIdDevolucion(),
                "Devolución (" + destino + ") de la salida " + detalle.getSalida().getIdSalida());
        return OperacionMapper.toResponse(dev);
    }
}
