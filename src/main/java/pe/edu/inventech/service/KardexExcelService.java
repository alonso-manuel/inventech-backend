package pe.edu.inventech.service;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.stereotype.Service;
import pe.edu.inventech.dto.MovimientoResponse;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class KardexExcelService {
    private final KardexService kardex;

    public KardexExcelService(KardexService kardex) {
        this.kardex = kardex;
    }

    public byte[] generar(Integer producto, Integer almacen, String tipo, LocalDate desde, LocalDate hasta)
            throws IOException {
        var pagina = kardex.buscar(producto, almacen, tipo, desde, hasta, 0, 200);
        if (pagina.contenido().isEmpty()) return new byte[0];
        var primero = pagina.contenido().getFirst();
        try (var libro = new SXSSFWorkbook(100)) {
            var hoja = libro.createSheet("Kardex");
            var cabecera = libro.createCellStyle();
            var fuente = libro.createFont();
            fuente.setBold(true);
            fuente.setColor(IndexedColors.WHITE.getIndex());
            cabecera.setFont(fuente);
            cabecera.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            cabecera.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            var fecha = libro.createCellStyle();
            fecha.setDataFormat(libro.createDataFormat().getFormat("dd/mm/yyyy hh:mm:ss"));
            var costo = libro.createCellStyle();
            costo.setDataFormat(libro.createDataFormat().getFormat("#,##0.00"));
            var titulo = hoja.createRow(0).createCell(0);
            titulo.setCellValue("INVENTECH   |   Kardex     •     " +
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
            titulo.setCellStyle(cabecera);
            hoja.addMergedRegion(new CellRangeAddress(0, 0, 0, 14));
            hoja.createRow(1).createCell(0).setCellValue(
                    "Producto: " + (producto == null ? "Todos" : primero.sku()) +
                    "    Almacén: " + (almacen == null ? "Todos" : primero.almacen()) +
                    "    Tipo: " + (tipo == null || tipo.isBlank() ? "Todos" : tipo) +
                    "    Desde: " + (desde == null ? "Inicio" : desde) +
                    "    Hasta: " + (hasta == null ? "Sin límite" : hasta));
            hoja.addMergedRegion(new CellRangeAddress(1, 1, 0, 14));
            String[] nombres = {"N.º", "Fecha y hora", "SKU", "Producto", "Almacén", "Tipo", "Stock anterior",
                    "Entrada", "Salida", "Saldo", "Costo unitario S/", "Documento", "N.º de serie", "Motivo", "Usuario"};
            int[] anchos = {10,24,20,56,24,24,18,13,13,13,21,22,24,36,30};
            var fila = hoja.createRow(2);
            for (int i = 0; i < nombres.length; i++) {
                hoja.setColumnWidth(i, anchos[i] * 256);
                var celda = fila.createCell(i);
                celda.setCellValue(nombres[i]);
                celda.setCellStyle(cabecera);
            }
            hoja.createFreezePane(0, 3);
            int numero = 0;
            int paginas = pagina.totalPaginas();
            for (int p = 0; p < paginas; p++) {
                if (p > 0) pagina = kardex.buscar(producto, almacen, tipo, desde, hasta, p, 200);
                for (MovimientoResponse m : pagina.contenido()) {
                    fila = hoja.createRow(numero + 3);
                    fila.createCell(0).setCellValue(++numero);
                    fila.createCell(1).setCellValue(m.fecha());
                    fila.getCell(1).setCellStyle(fecha);
                    fila.createCell(2).setCellValue(m.sku());
                    fila.createCell(3).setCellValue(m.producto());
                    fila.createCell(4).setCellValue(m.almacen());
                    fila.createCell(5).setCellValue(m.tipo());
                    fila.createCell(6).setCellValue(m.stockAnterior());
                    boolean entrada = m.stockResultante() > m.stockAnterior();
                    fila.createCell(entrada ? 7 : 8).setCellValue(m.cantidad());
                    fila.createCell(9).setCellValue(m.stockResultante());
                    if (m.costoUnitario() != null) {
                        fila.createCell(10).setCellValue(m.costoUnitario().doubleValue());
                        fila.getCell(10).setCellStyle(costo);
                    }
                    fila.createCell(11).setCellValue(m.documento());
                    fila.createCell(12).setCellValue(m.numeroSerie());
                    fila.createCell(13).setCellValue(m.motivo());
                    fila.createCell(14).setCellValue(m.usuario());
                }
            }
            hoja.setAutoFilter(new CellRangeAddress(2, numero + 2, 0, 14));
            var salida = new ByteArrayOutputStream();
            libro.write(salida);
            return salida.toByteArray();
        }
    }
}
