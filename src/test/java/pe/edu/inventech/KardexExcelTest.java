package pe.edu.inventech;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import pe.edu.inventech.dto.*;
import pe.edu.inventech.service.*;
import java.io.ByteArrayInputStream;
import java.time.LocalDateTime;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;

class KardexExcelTest {
    @Test
    void exportaTodasLasPaginasConFiltros() throws Exception {

        var entrada = new MovimientoResponse(1L, LocalDateTime.now(), 1, "001", "Adaptador", 2,
                "Central", "ENTRADA_COMPRA", 3, 0, 3, null, null, "Compra", "000123", "admin");
        var salida = new MovimientoResponse(2L, LocalDateTime.now(), 1, "001", "Adaptador", 2,
                "Central", "SALIDA", 1, 3, 2, null, null, "Salida", "000123", "admin");
        var servicio = new KardexService(null) {
            @Override
            public PaginaResponse<MovimientoResponse> buscar(Integer producto, Integer almacen, String tipo,
                    LocalDate desde, LocalDate hasta, int pagina, int tamanio) {
                assertEquals(1, producto);
                assertEquals(2, almacen);
                return new PaginaResponse<>(pagina == 0 ? Collections.nCopies(200, entrada) : List.of(salida),
                        pagina, tamanio, 201, 2);
            }
        };
        var bytes = new KardexExcelService(servicio).generar(1,2,null,null,null);
        try (var libro = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            var hoja = libro.getSheetAt(0);
            assertEquals(203, hoja.getLastRowNum());
            assertEquals(3, hoja.getRow(3).getCell(7).getNumericCellValue());
            assertEquals(1, hoja.getRow(203).getCell(8).getNumericCellValue());
            assertEquals("000123", hoja.getRow(203).getCell(12).getStringCellValue());
        }
    }
}
