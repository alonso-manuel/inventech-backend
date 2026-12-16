package pe.edu.inventech.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.inventech.service.KardexExcelService;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/kardex")
public class KardexExcelController {
    private final KardexExcelService excel;

    public KardexExcelController(KardexExcelService excel) {
        this.excel = excel;
    }

    @GetMapping(value = "/excel", produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public ResponseEntity<byte[]> descargar(@RequestParam(required = false) Integer idProducto,
            @RequestParam(required = false) Integer idAlmacen, @RequestParam(required = false) String tipo,
            @RequestParam(required = false) LocalDate desde, @RequestParam(required = false) LocalDate hasta)
            throws IOException {
        byte[] archivo = excel.generar(idProducto, idAlmacen, tipo, desde, hasta);
        if (archivo.length == 0) return ResponseEntity.noContent().build();
        String nombre = "Inventech_Kardex_" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + ".xlsx";
        return ResponseEntity.ok().header("Content-Disposition", "attachment; filename=\"" + nombre + "\"")
                .header("Cache-Control", "no-store").body(archivo);
    }
}
