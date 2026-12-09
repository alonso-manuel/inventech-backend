package pe.edu.inventech.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.inventech.dto.DashboardResponse;
import pe.edu.inventech.dto.ValorAlmacenResponse;
import pe.edu.inventech.mapper.OperacionMapper;
import pe.edu.inventech.repository.MovimientoRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Indicadores del panel principal. Son consultas de solo lectura y agregadas (sumas y conteos),
 * por eso se hacen con SQL directo sobre las tablas y las vistas vw_valorizacion_inventario y vw_stock_bajo.
 */
@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final JdbcTemplate jdbc;
    private final MovimientoRepository movimientoRepository;

    public DashboardService(JdbcTemplate jdbc, MovimientoRepository movimientoRepository) {
        this.jdbc = jdbc;
        this.movimientoRepository = movimientoRepository;
    }

    public DashboardResponse resumen() {
        LocalDate inicioMes = LocalDate.now().withDayOfMonth(1);

        long productos = contar("select count(*) from producto where activo = 1");
        long almacenes = contar("select count(*) from almacen where activo = 1");
        long unidades = contar("select coalesce(sum(stock), 0) from inventario");
        BigDecimal valor = monto("select coalesce(sum(valor_total_pen), 0) from vw_valorizacion_inventario");
        long stockBajo = contar("select count(*) from vw_stock_bajo");
        java.sql.Date desdeFecha = java.sql.Date.valueOf(inicioMes);
        java.sql.Timestamp desdeMomento = java.sql.Timestamp.valueOf(inicioMes.atStartOfDay());
        long compras = contar("select count(*) from compra where estado = 'REGISTRADA' and fecha_compra >= ?",
                desdeFecha);
        BigDecimal montoCompras = monto("""
                select coalesce(sum(dc.cantidad * dc.costo_unitario
                       * case c.moneda when 'USD' then c.tipo_cambio else 1 end), 0)
                from detalle_compra dc join compra c on c.id_compra = dc.id_compra
                where c.estado = 'REGISTRADA' and c.fecha_compra >= ?""", desdeFecha);
        long salidas = contar("select count(*) from salida where estado = 'REGISTRADA' and fecha_salida >= ?",
                desdeMomento);

        List<ValorAlmacenResponse> porAlmacen = jdbc.query("""
                select a.id_almacen, a.nombre, coalesce(sum(v.stock), 0) as unidades,
                       coalesce(sum(v.valor_total_pen), 0) as valor
                from almacen a left join vw_valorizacion_inventario v on v.id_almacen = a.id_almacen
                where a.activo = 1
                group by a.id_almacen, a.nombre
                order by a.nombre""",
                (rs, i) -> new ValorAlmacenResponse(rs.getInt("id_almacen"), rs.getString("nombre"),
                        rs.getLong("unidades"), rs.getBigDecimal("valor")));

        var ultimos = movimientoRepository.findTop10ByOrderByIdMovimientoDesc().stream()
                .map(OperacionMapper::toResponse).toList();

        return new DashboardResponse(productos, almacenes, unidades, valor, stockBajo, compras, montoCompras,
                salidas, porAlmacen, ultimos);
    }

    private long contar(String sql, Object... parametros) {
        Long n = jdbc.queryForObject(sql, Long.class, parametros);
        return n == null ? 0 : n.longValue();
    }

    private BigDecimal monto(String sql, Object... parametros) {
        BigDecimal valor = jdbc.queryForObject(sql, BigDecimal.class, parametros);
        return valor == null ? BigDecimal.ZERO : valor.setScale(2, java.math.RoundingMode.HALF_UP);
    }
}
