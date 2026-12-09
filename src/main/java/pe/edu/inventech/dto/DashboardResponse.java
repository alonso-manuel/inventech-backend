package pe.edu.inventech.dto;

import java.math.BigDecimal;
import java.util.List;

/** Indicadores del panel principal. Montos en soles (las compras en USD se convierten con su tipo de cambio). */
public record DashboardResponse(
        Long productosActivos,
        Long almacenesActivos,
        Long unidadesEnStock,
        BigDecimal valorInventarioPen,
        Long productosStockBajo,
        Long comprasDelMes,
        BigDecimal montoComprasDelMesPen,
        Long salidasDelMes,
        List<ValorAlmacenResponse> valorPorAlmacen,
        List<MovimientoResponse> ultimosMovimientos) {
}
