package pe.edu.inventech;

import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import pe.edu.inventech.service.DocumentoReporte;
import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class DocumentoReporteTest {
    @Test
    void verificaArchivos() throws Exception {
        var doc = new DocumentoReporte("Compras", "Proveedor 1");
        var t = doc.tabla("Compras","Fecha|SKU|Producto|Costo");
        assertEquals(204,doc.descargar("excel").getStatusCode().value());
        for(int i=0;i<201;i++)
            t.fila(LocalDate.now(),"00001","Teclado inalámbrico " + i, new BigDecimal("12.50"));
        doc.tabla("Detalle","Serie|Unidades").fila("001", 2);
        var resumen = doc.tabla("Resumen", "Almacén|Unidades");
        resumen.fila("Central", 31);
        resumen.fila("Gaming", 10);
        resumen.fila("Total", 41);
        try(var libro = new XSSFWorkbook(new ByteArrayInputStream(doc.descargar("excel").getBody()))) {
            assertEquals(3, libro.getNumberOfSheets());
            assertEquals("00001", libro.getSheetAt(0).getRow(203).getCell(1).getStringCellValue());
            assertEquals(12.5, libro.getSheetAt(0).getRow(203).getCell(3).getNumericCellValue());
        }
        var reader = new PdfReader(doc.descargar("pdf").getBody());
        assertTrue(reader.getNumberOfPages() > 1);
        assertTrue(new PdfTextExtractor(reader).getTextFromPage(1).contains("Teclado"));
        reader.close();
    }
}
