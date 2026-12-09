package pe.edu.inventech.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pe.edu.inventech.dto.PaginaResponse;
import pe.edu.inventech.dto.TrasladoRequest;
import pe.edu.inventech.dto.TrasladoResponse;
import pe.edu.inventech.dto.TrasladoResumenResponse;
import pe.edu.inventech.security.UsuarioActual;
import pe.edu.inventech.service.TrasladoService;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/traslados")
@Tag(name = "Traslados")
public class TrasladoController {

    private final TrasladoService trasladoService;
    private final UsuarioActual usuarioActual;

    public TrasladoController(TrasladoService trasladoService, UsuarioActual usuarioActual) {
        this.trasladoService = trasladoService;
        this.usuarioActual = usuarioActual;
    }

    @GetMapping
    @Operation(summary = "Listar traslados (paginado)",
            description = "Filtros opcionales: idAlmacen (origen o destino), desde, hasta")
    public ResponseEntity<PaginaResponse<TrasladoResumenResponse>> buscar(
            @RequestParam(required = false) Integer idAlmacen,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(trasladoService.buscar(idAlmacen, desde, hasta,
                Math.max(page, 0), Math.clamp(size, 1, 100)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle del traslado")
    public ResponseEntity<TrasladoResponse> obtener(@PathVariable Integer id) {
        return ResponseEntity.ok(trasladoService.obtener(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'ALMACENERO')")
    @Operation(summary = "Registrar traslado", description = "Resta en el origen, suma en el destino y mueve las unidades")
    public ResponseEntity<TrasladoResponse> registrar(@Valid @RequestBody TrasladoRequest request) {
        TrasladoResponse creado = trasladoService.registrar(request, usuarioActual.id());
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creado.idTraslado()).toUri()).body(creado);
    }
}
