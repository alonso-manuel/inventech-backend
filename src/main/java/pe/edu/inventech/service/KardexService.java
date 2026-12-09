package pe.edu.inventech.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.inventech.dto.MovimientoResponse;
import pe.edu.inventech.dto.PaginaResponse;
import pe.edu.inventech.mapper.OperacionMapper;
import pe.edu.inventech.model.TipoMovimiento;
import pe.edu.inventech.repository.MovimientoRepository;

import java.time.LocalDate;

/** Consulta del kardex (historial de movimientos de stock), del más antiguo al más reciente. */
@Service
@Transactional(readOnly = true)
public class KardexService {

    private final MovimientoRepository movimientoRepository;

    public KardexService(MovimientoRepository movimientoRepository) {
        this.movimientoRepository = movimientoRepository;
    }

    public PaginaResponse<MovimientoResponse> buscar(Integer idProducto, Integer idAlmacen, String tipo,
                                                     LocalDate desde, LocalDate hasta, int pagina, int tamanio) {
        var page = movimientoRepository.kardex(idProducto, idAlmacen,
                        Enums.valor(TipoMovimiento.class, tipo, "Tipo"),
                        desde == null ? null : desde.atStartOfDay(),
                        hasta == null ? null : hasta.plusDays(1).atStartOfDay(),
                        PageRequest.of(pagina, tamanio, Sort.by("fecha", "idMovimiento")))
                .map(OperacionMapper::toResponse);
        return PaginaResponse.de(page);
    }
}
