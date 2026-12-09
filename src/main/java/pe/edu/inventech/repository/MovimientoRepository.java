package pe.edu.inventech.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.inventech.model.Movimiento;
import pe.edu.inventech.model.TipoMovimiento;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Kardex: solo se insertan filas y se consultan. */
public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    List<Movimiento> findByIdCompraOrderByIdMovimientoAsc(Integer idCompra);

    List<Movimiento> findByIdSalidaOrderByIdMovimientoAsc(Integer idSalida);

    List<Movimiento> findByIdTrasladoOrderByIdMovimientoAsc(Integer idTraslado);

    /** Kardex con filtros opcionales (fechas: desde inclusiva, hasta exclusiva). */
    @Query(value = """
            select m from Movimiento m join fetch m.producto p join fetch m.almacen a join fetch m.usuario
            left join fetch m.unidad
            where (:idProducto is null or p.idProducto = :idProducto)
              and (:idAlmacen is null or a.idAlmacen = :idAlmacen)
              and (:tipo is null or m.tipo = :tipo)
              and (:desde is null or m.fecha >= :desde)
              and (:hasta is null or m.fecha < :hasta)""",
            countQuery = """
            select count(m) from Movimiento m
            where (:idProducto is null or m.producto.idProducto = :idProducto)
              and (:idAlmacen is null or m.almacen.idAlmacen = :idAlmacen)
              and (:tipo is null or m.tipo = :tipo)
              and (:desde is null or m.fecha >= :desde)
              and (:hasta is null or m.fecha < :hasta)""")
    Page<Movimiento> kardex(@Param("idProducto") Integer idProducto,
                            @Param("idAlmacen") Integer idAlmacen,
                            @Param("tipo") TipoMovimiento tipo,
                            @Param("desde") LocalDateTime desde,
                            @Param("hasta") LocalDateTime hasta,
                            Pageable pageable);

    /** Últimos movimientos para el dashboard. */
    @EntityGraph(attributePaths = {"producto", "almacen", "usuario", "unidad"})
    List<Movimiento> findTop10ByOrderByIdMovimientoDesc();

    /** Último movimiento de un producto en un almacén (su stock resultante debe ser el stock actual). */
    Optional<Movimiento> findFirstByProductoIdProductoAndAlmacenIdAlmacenOrderByIdMovimientoDesc(
            Integer idProducto, Integer idAlmacen);
}
