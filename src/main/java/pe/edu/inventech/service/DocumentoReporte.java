package pe.edu.inventech.service;

import com.lowagie.text.Document;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.http.ResponseEntity;

import java.awt.Color;
import java.io.*;
import java.math.BigDecimal;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import pe.edu.inventech.dto.PaginaResponse;

public class DocumentoReporte {
    private final String titulo;
    private final List<Tabla> tablas = new ArrayList<>();
    private final String contexto;
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public DocumentoReporte(String titulo, String filtros) {
        this.titulo = titulo;
        contexto = LocalDateTime.now().format(HORA) + "     " + filtros;
    }

    public record Tabla(String nombre, String[] columnas, List<Object[]> filas) {
        public void fila(Object... valores) { filas.add(valores); }
    }

    public Tabla tabla(String nombre, String columnas) {
        return tabla(nombre, columnas.split("[|]"));
    }

    public Tabla tabla(String nombre, String[] columnas) {
        var t = new Tabla(nombre, columnas, new ArrayList<>());
        tablas.add(t);
        return t;
    }

    public static <T> List<T> todas(Function<Integer, PaginaResponse<T>> consulta) {
        var p = consulta.apply(0);
        var datos = new ArrayList<>(p.contenido());
        for (int i = 1; i < p.totalPaginas(); i++) datos.addAll(consulta.apply(i).contenido());
        return datos;
    }

    public ResponseEntity<byte[]> descargar(String formato) throws IOException {
        if (tablas.getFirst().filas.isEmpty()) return ResponseEntity.noContent().build();
        boolean pdf = formato.equals("pdf");
        String archivo = "Inventech_" + titulo.replace(' ', '_') + "_" +
                LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + (pdf ? ".pdf" : ".xlsx");
        var out = new ByteArrayOutputStream();
        if (pdf) pdf(out); else excel(out);
        return ResponseEntity.ok().header("Cache-Control", "no-store")
                .header("Content-Disposition", "attachment; filename=\"" + archivo + "\"")
                .header("Content-Type", pdf ? "application/pdf" :
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .body(out.toByteArray());
    }

    private static String texto(Object v) {
        if (v instanceof LocalDateTime d) return d.format(HORA);
        if (v instanceof LocalDate d) return d.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        if (v instanceof Boolean b) return b ? "Sí" : "No";
        return Objects.toString(v, "");
    }

    private void excel(OutputStream out) throws IOException {
        try (var libro = new SXSSFWorkbook(100)) {
            var azul = libro.createCellStyle();
            var letra = libro.createFont();
            letra.setBold(true);
            letra.setColor(IndexedColors.WHITE.getIndex());
            azul.setFont(letra);
            azul.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            azul.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            var fecha = libro.createCellStyle();
            fecha.setDataFormat(libro.createDataFormat().getFormat("dd/mm/yyyy hh:mm:ss"));
            var dia = libro.createCellStyle();
            dia.setDataFormat(libro.createDataFormat().getFormat("dd/mm/yyyy"));
            var importe = libro.createCellStyle();
            importe.setDataFormat(libro.createDataFormat().getFormat("#,##0.00"));
            for (var t : tablas) {
                var hoja = libro.createSheet(t.nombre);
                int n = t.columnas.length;
                var tituloCelda = hoja.createRow(0).createCell(0);
                tituloCelda.setCellValue("INVENTECH    /    " + titulo + "    /    " + t.nombre);
                tituloCelda.setCellStyle(azul);
                hoja.createRow(1).createCell(0).setCellValue(contexto);
                for (int i = 0; i < 2; i++) hoja.addMergedRegion(new CellRangeAddress(i,i,0,n-1));
                var cabecera = hoja.createRow(2);
                int[] ancho = new int[n];
                for (int i = 0; i < n; i++) {
                    var c = cabecera.createCell(i);
                    c.setCellValue(t.columnas[i]);
                    c.setCellStyle(azul);
                    ancho[i] = Math.max(14, t.columnas[i].length()+6);
                }
                int fila = 3;
                for (var datos : t.filas) {
                    var r = hoja.createRow(fila++);
                    for (int i = 0; i < n; i++) {
                        var c = r.createCell(i);
                        Object v = datos[i];
                        ancho[i] = Math.max(ancho[i], Math.min(85, texto(v).length()+5));
                        if (v instanceof LocalDateTime d) { c.setCellValue(d); c.setCellStyle(fecha); }
                        else if (v instanceof LocalDate d) { c.setCellValue(d); c.setCellStyle(dia); }
                        else if (v instanceof Number num) {
                            c.setCellValue(num.doubleValue());
                            if (v instanceof BigDecimal) c.setCellStyle(importe);
                        } else c.setCellValue(texto(v));
                    }
                }
                for (int i = 0; i < n; i++) hoja.setColumnWidth(i, ancho[i]*256);
                if (t.nombre.equals("Resumen") && fila > 4) {
                    var formato = hoja.getSheetConditionalFormatting();
                    var regla = formato.createConditionalFormattingRule(
                            new org.apache.poi.xssf.usermodel.XSSFColor(new Color(82,165,223), null));
                    formato.addConditionalFormatting(new CellRangeAddress[]{new CellRangeAddress(3,fila-2,1,1)}, regla);
                }
                hoja.createFreezePane(0,3);
                hoja.setAutoFilter(new CellRangeAddress(2,Math.max(2,fila-1),0,n-1));
            }
            libro.write(out);
        }
    }

    private void pdf(OutputStream out) {
        var doc = new Document(PageSize.A4.rotate(), 28,28,35,35);
        var writer = PdfWriter.getInstance(doc, out);
        var normal = new com.lowagie.text.Font(com.lowagie.text.Font.HELVETICA,8);
        var blanco = new com.lowagie.text.Font(com.lowagie.text.Font.HELVETICA,8,1,Color.WHITE);
        writer.setPageEvent(new PdfPageEventHelper() {
            public void onEndPage(PdfWriter w, Document d) {
                ColumnText.showTextAligned(w.getDirectContent(), 2,
                        new Phrase("Inventech   /   " + titulo + "    •    Página " + w.getPageNumber(), normal),
                        d.right(), 16, 0);
            }
        });
        doc.open();
        doc.add(new Paragraph("INVENTECH    /    " + titulo,
                new com.lowagie.text.Font(com.lowagie.text.Font.HELVETICA,16,1,new Color(21,53,94))));
        doc.add(new Paragraph(contexto, normal));
        for (var t : tablas) {
            doc.add(new Paragraph(t.nombre));
            var tabla = new PdfPTable(t.columnas.length);
            tabla.setWidthPercentage(100);
            tabla.setSpacingBefore(6);
            tabla.setHeaderRows(1);
            tabla.setSplitLate(false);
            float[] pesos = new float[t.columnas.length];
            for (int i=0; i<pesos.length; i++) {
                String nombre = t.columnas[i];
                pesos[i] = nombre.matches("Producto|Detalle|Motivo|Series|Proveedor") ? 2.6f :
                        nombre.matches("Fecha|Usuario|Almacén|Tipo|Documento|SKU") ? 1.55f : 1;
                var c = new PdfPCell(new Phrase(nombre, blanco));
                c.setBackgroundColor(new Color(21,53,94));
                c.setPadding(5);
                tabla.addCell(c);
            }
            tabla.setWidths(pesos);
            int fila = 0;
            for (var datos : t.filas) {
                fila++;
                for (var v : datos) {
                    var c = new PdfPCell(new Phrase(texto(v), normal));
                    c.setPadding(4);
                    c.setBorderColor(new Color(218,225,235));
                    if (fila%2 == 0) c.setBackgroundColor(new Color(242,246,251));
                    if (v instanceof Number) c.setHorizontalAlignment(2);
                    tabla.addCell(c);
                }
            }
            doc.add(tabla);
        }
        if (titulo.startsWith("Salida ") || titulo.startsWith("Traslado "))
            doc.add(new Paragraph("\n\n    Entregué __________________________                 Recibí __________________________"));
        doc.close();
    }
}
