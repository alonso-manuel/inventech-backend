package pe.edu.inventech.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.inventech.dto.InventarioResponse;
import pe.edu.inventech.dto.PaginaResponse;
import pe.edu.inventech.dto.StockBajoResponse;
import pe.edu.inventech.dto.UnidadSerieResponse;
import pe.edu.inventech.service.InventarioService;

import java.util.List;

/** Consultas de stock (solo lectura: el stock cambia con compras, salidas, traslados y ajustes). */
@RestController
@RequestMapping("/api")
@Tag(name = "Inventario")
public class InventarioController {

    private final InventarioService inventarioService;

    public InventarioController(InventarioService inventarioService) {
        this.inventarioService = inventarioService;
    }

    @GetMapping("/inventario")
    @Operation(summary = "Stock por producto y almacén (paginado)",
            description = "Filtros opcionales: idAlmacen, idProducto, texto (nombre o SKU), soloConStock")
    public ResponseEntity<PaginaResponse<InventarioResponse>> buscar(
            @RequestParam(required = false) Integer idAlmacen,
            @RequestParam(required = false) Integer idProducto,
            @RequestParam(required = false) String texto,
            @RequestParam(defaultValue = "false") boolean soloConStock,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(inventarioService.buscar(idAlmacen, idProducto, texto, soloConStock,
                Math.max(page, 0), Math.clamp(size, 1, 100)));
    }

    @GetMapping("/inventario/alertas")
    @Operation(summary = "Productos con stock igual o menor al stock mínimo")
    public ResponseEntity<List<StockBajoResponse>> alertas() {
        return ResponseEntity.ok(inventarioService.alertas());
    }

    @GetMapping("/unidades")
    @Operation(summary = "Unidades con número de serie (paginado)",
            description = "Filtros opcionales: idProducto, idAlmacen, estado (DISPONIBLE, VENDIDO, EN_GARANTIA, "
                    + "DEFECTUOSO, BAJA), serie")
    public ResponseEntity<PaginaResponse<UnidadSerieResponse>> unidades(
            @RequestParam(required = false) Integer idProducto,
            @RequestParam(required = false) Integer idAlmacen,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) String serie,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(inventarioService.buscarUnidades(idProducto, idAlmacen, estado, serie,
                Math.max(page, 0), Math.clamp(size, 1, 100)));
    }
}
