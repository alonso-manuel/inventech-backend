package pe.edu.inventech.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.inventech.dto.TipoComprobanteResponse;
import pe.edu.inventech.service.ProveedorService;

import java.util.List;

@RestController
@RequestMapping("/api/tipos-comprobante")
@Tag(name = "Compras")
public class TipoComprobanteController {

    private final ProveedorService proveedorService;

    public TipoComprobanteController(ProveedorService proveedorService) {
        this.proveedorService = proveedorService;
    }

    @GetMapping
    @Operation(summary = "Listar tipos de comprobante (Factura, Boleta, Guía)")
    public ResponseEntity<List<TipoComprobanteResponse>> listar() {
        return ResponseEntity.ok(proveedorService.listarTiposComprobante());
    }
}
