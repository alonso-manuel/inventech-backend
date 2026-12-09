package pe.edu.inventech.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.inventech.dto.AjusteRequest;
import pe.edu.inventech.dto.MovimientoResponse;
import pe.edu.inventech.mapper.OperacionMapper;
import pe.edu.inventech.model.*;

import java.util.List;

/**
 * Ajustes de inventario (conteo físico, merma, hallazgo). No tienen tabla propia:
 * quedan en el kardex como AJUSTE_POSITIVO o AJUSTE_NEGATIVO con su motivo obligatorio.
 */
@Service
public class AjusteService {

    private final UnidadService unidadService;
    private final StockService stockService;
    private final AuditoriaService auditoriaService;

    public AjusteService(UnidadService unidadService, StockService stockService, AuditoriaService auditoriaService) {
        this.unidadService = unidadService;
        this.stockService = stockService;
        this.auditoriaService = auditoriaService;
    }

    @Transactional
    public MovimientoResponse registrar(AjusteRequest request, Integer idUsuario) {
        Producto producto = unidadService.producto(request.idProducto());
        Almacen almacen = unidadService.almacenActivo(request.idAlmacen());
        String motivo = Textos.limpiar(request.motivo());
        boolean positivo = "POSITIVO".equals(request.tipo());

        if (positivo) {
            unidadService.crearPorAjuste(producto, almacen, request.cantidad(), request.series());
        } else {
            List<UnidadSerie> unidades = unidadService.seleccionar(producto, almacen, request.cantidad(),
                    request.idsUnidades());
            unidades.forEach(u -> u.setEstado(EstadoUnidad.BAJA));
        }
        Movimiento m = stockService.registrar(producto, almacen,
                positivo ? TipoMovimiento.AJUSTE_POSITIVO : TipoMovimiento.AJUSTE_NEGATIVO,
                request.cantidad(), null, motivo, idUsuario, null);

        auditoriaService.registrarOperacion(idUsuario, AuditoriaService.CREAR, "ajuste", producto.getIdProducto(),
                "Ajuste " + request.tipo() + " de " + request.cantidad() + " " + producto.getSku() + " en "
                        + almacen.getNombre() + ": " + motivo);
        return OperacionMapper.toResponse(m);
    }
}
