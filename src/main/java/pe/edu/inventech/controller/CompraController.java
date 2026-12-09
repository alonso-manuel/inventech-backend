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
import pe.edu.inventech.service.CompraService;

import java.net.URI;
import java.time.LocalDate;

/**
 * Compras (entradas de mercadería). Una compra no se edita ni se borra: se anula.
 * Consultar: cualquier usuario autenticado. Registrar: ADMIN, GERENTE o ALMACENERO. Anular: ADMIN o GERENTE.
 */
@RestController
@RequestMapping("/api/compras")
@Tag(name = "Compras")
public class CompraController {

    private final CompraService compraService;
    private final UsuarioActual usuarioActual;

    public CompraController(CompraService compraService, UsuarioActual usuarioActual) {
        this.compraService = compraService;
        this.usuarioActual = usuarioActual;
    }

    @GetMapping
    @Operation(summary = "Listar compras (paginado)",
            description = "Filtros opcionales: idProveedor, estado (REGISTRADA, ANULADA), desde y hasta (yyyy-MM-dd)")
    public ResponseEntity<PaginaResponse<CompraResumenResponse>> buscar(
            @RequestParam(required = false) Integer idProveedor,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(compraService.buscar(idProveedor, estado, desde, hasta,
                Math.max(page, 0), Math.clamp(size, 1, 100)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de la compra con sus números de serie")
    public ResponseEntity<CompraResponse> obtener(@PathVariable Integer id) {
        return ResponseEntity.ok(compraService.obtener(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'ALMACENERO')")
    @Operation(summary = "Registrar compra",
            description = "Ingresa la mercadería al almacén: crea las unidades con serie, suma stock y escribe el kardex")
    public ResponseEntity<CompraResponse> registrar(@Valid @RequestBody CompraRequest request) {
        CompraResponse creada = compraService.registrar(request, usuarioActual.id());
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creada.idCompra()).toUri();
        return ResponseEntity.created(ubicacion).body(creada);
    }

    @PutMapping("/{id}/anular")
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
    @Operation(summary = "Anular compra",
            description = "Retira el stock ingresado y da de baja sus unidades. 409 si alguna unidad ya salió")
    public ResponseEntity<CompraResponse> anular(@PathVariable Integer id,
                                                 @Valid @RequestBody AnulacionRequest request) {
        return ResponseEntity.ok(compraService.anular(id, request, usuarioActual.id()));
    }
}
