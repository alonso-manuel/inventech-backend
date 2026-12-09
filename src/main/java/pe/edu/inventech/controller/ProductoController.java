package pe.edu.inventech.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.inventech.dto.ProductoRequest;
import pe.edu.inventech.dto.ProductoResponse;
import pe.edu.inventech.security.UsuarioActual;
import pe.edu.inventech.service.ProductoService;
import pe.edu.inventech.dto.PaginaResponse;
import pe.edu.inventech.dto.ProductoResumenResponse;

import java.net.URI;

/**
 * CRUD de productos con su ficha técnica.
 * Consultar: cualquier usuario autenticado. Crear, actualizar y eliminar: ADMIN o GERENTE.
 */
@RestController
@RequestMapping("/api/productos")
@Tag(name = "Catálogo - Productos")
public class ProductoController {

    private final ProductoService servicio;
    private final UsuarioActual usuarioActual;

    public ProductoController(ProductoService servicio, UsuarioActual usuarioActual) {
        this.servicio = servicio;
        this.usuarioActual = usuarioActual;
    }

    @GetMapping
    @Operation(summary = "Buscar productos (paginado)",
            description = "Filtros opcionales: texto (nombre, SKU o modelo), idCategoria, idSubcategoria, idMarca, activo")
    public ResponseEntity<PaginaResponse<ProductoResumenResponse>> buscar(
            @RequestParam(required = false) String texto,
            @RequestParam(required = false) Integer idCategoria,
            @RequestParam(required = false) Integer idSubcategoria,
            @RequestParam(required = false) Integer idMarca,
            @RequestParam(required = false) Boolean activo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(servicio.buscar(texto, idCategoria, idSubcategoria, idMarca, activo,
                Math.max(page, 0), Math.clamp(size, 1, 100)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle con ficha técnica")
    public ResponseEntity<ProductoResponse> obtener(@PathVariable Integer id) {
        return ResponseEntity.ok(servicio.obtener(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
    @Operation(summary = "Crear")
    public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody ProductoRequest request) {
        ProductoResponse creado = servicio.crear(request, usuarioActual.id());
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creado.idProducto()).toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
    @Operation(summary = "Actualizar")
    public ResponseEntity<ProductoResponse> actualizar(@PathVariable Integer id, @Valid @RequestBody ProductoRequest request) {
        return ResponseEntity.ok(servicio.actualizar(id, request, usuarioActual.id()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
    @Operation(summary = "Eliminar", description = "409 si está en uso: en ese caso se debe desactivar con PUT")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        servicio.eliminar(id, usuarioActual.id());
        return ResponseEntity.noContent().build();
    }
}
