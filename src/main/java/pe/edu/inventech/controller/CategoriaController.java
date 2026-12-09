package pe.edu.inventech.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.inventech.dto.CategoriaRequest;
import pe.edu.inventech.dto.CategoriaResponse;
import pe.edu.inventech.security.UsuarioActual;
import pe.edu.inventech.service.CategoriaService;

import java.net.URI;
import java.util.List;

/**
 * CRUD de categorías.
 * Consultar: cualquier usuario autenticado. Crear, actualizar y eliminar: ADMIN o GERENTE.
 */
@RestController
@RequestMapping("/api/categorias")
@Tag(name = "Catálogo - Categorías")
public class CategoriaController {

    private final CategoriaService servicio;
    private final UsuarioActual usuarioActual;

    public CategoriaController(CategoriaService servicio, UsuarioActual usuarioActual) {
        this.servicio = servicio;
        this.usuarioActual = usuarioActual;
    }

    @GetMapping
    @Operation(summary = "Listar")
    public ResponseEntity<List<CategoriaResponse>> listar() {
        return ResponseEntity.ok(servicio.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener por id")
    public ResponseEntity<CategoriaResponse> obtener(@PathVariable Integer id) {
        return ResponseEntity.ok(servicio.obtener(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
    @Operation(summary = "Crear")
    public ResponseEntity<CategoriaResponse> crear(@Valid @RequestBody CategoriaRequest request) {
        CategoriaResponse creado = servicio.crear(request, usuarioActual.id());
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creado.idCategoria()).toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
    @Operation(summary = "Actualizar")
    public ResponseEntity<CategoriaResponse> actualizar(@PathVariable Integer id, @Valid @RequestBody CategoriaRequest request) {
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
