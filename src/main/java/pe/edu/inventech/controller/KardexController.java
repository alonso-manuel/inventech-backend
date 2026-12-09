package pe.edu.inventech.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.inventech.dto.AjusteRequest;
import pe.edu.inventech.dto.DashboardResponse;
import pe.edu.inventech.dto.MovimientoResponse;
import pe.edu.inventech.dto.PaginaResponse;
import pe.edu.inventech.security.UsuarioActual;
import pe.edu.inventech.service.AjusteService;
import pe.edu.inventech.service.DashboardService;
import pe.edu.inventech.service.KardexService;

import java.time.LocalDate;

/** Kardex, ajustes de inventario y dashboard. */
@RestController
@RequestMapping("/api")
@Tag(name = "Kardex y dashboard")
public class KardexController {

    private final KardexService kardexService;
    private final AjusteService ajusteService;
    private final DashboardService dashboardService;
    private final UsuarioActual usuarioActual;

    public KardexController(KardexService kardexService, AjusteService ajusteService,
                            DashboardService dashboardService, UsuarioActual usuarioActual) {
        this.kardexService = kardexService;
        this.ajusteService = ajusteService;
        this.dashboardService = dashboardService;
        this.usuarioActual = usuarioActual;
    }

    @GetMapping("/kardex")
    @Operation(summary = "Kardex (paginado, del más antiguo al más reciente)",
            description = "Filtros opcionales: idProducto, idAlmacen, tipo (ENTRADA_COMPRA, SALIDA, DEVOLUCION, "
                    + "TRASLADO_SALIDA, TRASLADO_ENTRADA, AJUSTE_POSITIVO, AJUSTE_NEGATIVO), desde, hasta")
    public ResponseEntity<PaginaResponse<MovimientoResponse>> kardex(
            @RequestParam(required = false) Integer idProducto,
            @RequestParam(required = false) Integer idAlmacen,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(kardexService.buscar(idProducto, idAlmacen, tipo, desde, hasta,
                Math.max(page, 0), Math.clamp(size, 1, 200)));
    }

    @PostMapping("/ajustes")
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
    @Operation(summary = "Registrar ajuste de inventario",
            description = "POSITIVO (con series nuevas si el producto las controla) o NEGATIVO (con las unidades "
                    + "que se dan de baja). El motivo es obligatorio")
    public ResponseEntity<MovimientoResponse> ajustar(@Valid @RequestBody AjusteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ajusteService.registrar(request, usuarioActual.id()));
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Indicadores del panel principal")
    public ResponseEntity<DashboardResponse> dashboard() {
        return ResponseEntity.ok(dashboardService.resumen());
    }
}
