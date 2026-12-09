package pe.edu.inventech.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.inventech.dto.DevolucionRequest;
import pe.edu.inventech.dto.DevolucionResponse;
import pe.edu.inventech.dto.PaginaResponse;
import pe.edu.inventech.security.UsuarioActual;
import pe.edu.inventech.service.DevolucionService;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/devoluciones")
@Tag(name = "Devoluciones")
public class DevolucionController {

    private final DevolucionService devolucionService;
    private final UsuarioActual usuarioActual;

    public DevolucionController(DevolucionService devolucionService, UsuarioActual usuarioActual) {
        this.devolucionService = devolucionService;
        this.usuarioActual = usuarioActual;
    }

    @GetMapping
    @Operation(summary = "Listar devoluciones (paginado)", description = "Filtros opcionales: desde, hasta")
    public ResponseEntity<PaginaResponse<DevolucionResponse>> buscar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(devolucionService.buscar(desde, hasta, Math.max(page, 0), Math.clamp(size, 1, 100)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'ALMACENERO')")
    @Operation(summary = "Registrar devolución",
            description = "REINGRESO: vuelve al stock (kardex DEVOLUCION). BAJA: la unidad se descarta")
    public ResponseEntity<DevolucionResponse> registrar(@Valid @RequestBody DevolucionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(devolucionService.registrar(request, usuarioActual.id()));
    }
}
