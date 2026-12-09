package pe.edu.inventech.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.inventech.dto.SubcategoriaRequest;
import pe.edu.inventech.dto.SubcategoriaResponse;
import pe.edu.inventech.security.UsuarioActual;
import pe.edu.inventech.service.SubcategoriaService;

import java.net.URI;
import java.util.List;

/**
 * CRUD de subcategorías con su plantilla de ficha técnica (N:M con características).
 * Consultar: cualquier usuario autenticado. Crear, actualizar y eliminar: ADMIN o GERENTE.
 */
@RestController
@RequestMapping("/api/subcategorias")
@Tag(name = "Catálogo - Subcategorías")
public class SubcategoriaController {

    private final SubcategoriaService servicio;
    private final UsuarioActual usuarioActual;

    public SubcategoriaController(SubcategoriaService servicio, UsuarioActual usuarioActual) {
        this.servicio = servicio;
        this.usuarioActual = usuarioActual;
    }

    @GetMapping
    @Operation(summary = "Listar", description = "Filtro opcional idCategoria")
    public ResponseEntity<List<SubcategoriaResponse>> listar(@RequestParam(required = false) Integer idCategoria) {
        return ResponseEntity.ok(servicio.listar(idCategoria));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle con la plantilla de características")
    public ResponseEntity<SubcategoriaResponse> obtener(@PathVariable Integer id) {
        return ResponseEntity.ok(servicio.obtener(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
    @Operation(summary = "Crear")
    public ResponseEntity<SubcategoriaResponse> crear(@Valid @RequestBody SubcategoriaRequest request) {
        SubcategoriaResponse creado = servicio.crear(request, usuarioActual.id());
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creado.idSubcategoria()).toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
    @Operation(summary = "Actualizar")
    public ResponseEntity<SubcategoriaResponse> actualizar(@PathVariable Integer id, @Valid @RequestBody SubcategoriaRequest request) {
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
