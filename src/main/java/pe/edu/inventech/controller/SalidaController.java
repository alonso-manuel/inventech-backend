package pe.edu.inventech.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.inventech.dto.*;
import pe.edu.inventech.security.UsuarioActual;
import pe.edu.inventech.service.SalidaService;

import java.time.LocalDate;

/**
 * Salidas de mercadería. No se editan ni se borran: se anulan.
 * Consultar: autenticado. Registrar: ADMIN, GERENTE o ALMACENERO. Anular: ADMIN o GERENTE.
 */
@RestController
@RequestMapping("/api/salidas")
@Tag(name = "Salidas")
public class SalidaController {

    private final SalidaService salidaService;
    private final UsuarioActual usuarioActual;

    public SalidaController(SalidaService salidaService, UsuarioActual usuarioActual) {
        this.salidaService = salidaService;
        this.usuarioActual = usuarioActual;
    }

    @GetMapping
    @Operation(summary = "Listar salidas (paginado)",
            description = "Filtros opcionales: tipo (VENTA, DESPACHO, ARMADO), estado, idAlmacen, desde, hasta")
    public ResponseEntity<PaginaResponse<SalidaResumenResponse>> buscar(
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) Integer idAlmacen,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(salidaService.buscar(tipo, estado, idAlmacen, desde, hasta,
                Math.max(page, 0), Math.clamp(size, 1, 100)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de la salida con sus unidades y lo ya devuelto")
    public ResponseEntity<SalidaResponse> obtener(@PathVariable Integer id) {
        return ResponseEntity.ok(salidaService.obtener(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'ALMACENERO')")
    @Operation(summary = "Registrar salida", description = "Resta stock, marca las unidades como VENDIDO y escribe el kardex")
    public ResponseEntity<SalidaResponse> registrar(@Valid @RequestBody SalidaRequest request) {
        SalidaResponse creada = salidaService.registrar(request, usuarioActual.id());
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creada.idSalida()).toUri()).body(creada);
    }

    @PutMapping("/{id}/anular")
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
    @Operation(summary = "Anular salida", description = "Devuelve el stock. 409 si ya tiene devoluciones")
    public ResponseEntity<SalidaResponse> anular(@PathVariable Integer id, @Valid @RequestBody AnulacionRequest request) {
        return ResponseEntity.ok(salidaService.anular(id, request, usuarioActual.id()));
    }
}
