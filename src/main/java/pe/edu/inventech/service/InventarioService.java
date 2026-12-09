package pe.edu.inventech.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.inventech.dto.InventarioResponse;
import pe.edu.inventech.dto.PaginaResponse;
import pe.edu.inventech.dto.StockBajoResponse;
import pe.edu.inventech.dto.UnidadSerieResponse;
import pe.edu.inventech.exception.ReglaNegocioException;
import pe.edu.inventech.mapper.AlmacenMapper;
import pe.edu.inventech.model.EstadoUnidad;
import pe.edu.inventech.repository.InventarioRepository;
import pe.edu.inventech.repository.UnidadSerieRepository;

import java.util.List;
import org.springframework.http.HttpStatus;

/** Consultas de stock, alertas y unidades con número de serie. */
@Service
@Transactional(readOnly = true)
public class InventarioService {

    private final InventarioRepository inventarioRepository;
    private final UnidadSerieRepository unidadSerieRepository;

    public InventarioService(InventarioRepository inventarioRepository,
                             UnidadSerieRepository unidadSerieRepository) {
        this.inventarioRepository = inventarioRepository;
        this.unidadSerieRepository = unidadSerieRepository;
    }

    public PaginaResponse<InventarioResponse> buscar(Integer idAlmacen, Integer idProducto, String texto,
                                                     boolean soloConStock, int pagina, int tamanio) {
        String patron = (texto == null || texto.isBlank()) ? null : "%" + texto.trim().toLowerCase() + "%";
        var page = inventarioRepository.buscar(idAlmacen, idProducto, patron, soloConStock,
                        PageRequest.of(pagina, tamanio, Sort.by("producto.nombre", "almacen.nombre")))
                .map(AlmacenMapper::toResponse);
        return PaginaResponse.de(page);
    }

    public List<StockBajoResponse> alertas() {
        return inventarioRepository.alertasStockBajo().stream()
                .map(v -> new StockBajoResponse(v.getIdProducto(), v.getSku(), v.getProducto(),
                        v.getStockMinimo(), v.getStockTotal()))
                .toList();
    }

    public PaginaResponse<UnidadSerieResponse> buscarUnidades(Integer idProducto, Integer idAlmacen,
                                                             String estado, String serie,
                                                             int pagina, int tamanio) {
        EstadoUnidad filtroEstado = null;
        if (estado != null && !estado.isBlank()) {
            try {
                filtroEstado = EstadoUnidad.valueOf(estado.trim().toUpperCase());
            } catch (IllegalArgumentException ex) {
                throw new ReglaNegocioException("Estado inválido: " + estado, HttpStatus.BAD_REQUEST);
            }
        }
        String patron = (serie == null || serie.isBlank()) ? null : "%" + serie.trim().toUpperCase() + "%";
        var page = unidadSerieRepository.buscar(idProducto, idAlmacen, filtroEstado, patron,
                        PageRequest.of(pagina, tamanio, Sort.by(Sort.Direction.DESC, "fechaIngreso")))
                .map(AlmacenMapper::toResponse);
        return PaginaResponse.de(page);
    }
}
