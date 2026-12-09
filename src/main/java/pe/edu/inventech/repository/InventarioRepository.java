package pe.edu.inventech.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.inventech.model.Inventario;

import java.util.List;
import java.util.Optional;

public interface InventarioRepository extends JpaRepository<Inventario, Integer> {

    Optional<Inventario> findByProductoIdProductoAndAlmacenIdAlmacen(Integer idProducto, Integer idAlmacen);

    /** Stock por producto y almacén con filtros opcionales. */
    @Query(value = """
            select i from Inventario i join fetch i.producto p join fetch i.almacen a
            where (:idAlmacen is null or a.idAlmacen = :idAlmacen)
              and (:idProducto is null or p.idProducto = :idProducto)
              and (:texto is null or lower(p.nombre) like :texto or lower(p.sku) like :texto)
              and (:soloConStock = false or i.stock > 0)""",
            countQuery = """
            select count(i) from Inventario i join i.producto p join i.almacen a
            where (:idAlmacen is null or a.idAlmacen = :idAlmacen)
              and (:idProducto is null or p.idProducto = :idProducto)
              and (:texto is null or lower(p.nombre) like :texto or lower(p.sku) like :texto)
              and (:soloConStock = false or i.stock > 0)""")
    Page<Inventario> buscar(@Param("idAlmacen") Integer idAlmacen,
                            @Param("idProducto") Integer idProducto,
                            @Param("texto") String texto,
                            @Param("soloConStock") boolean soloConStock,
                            Pageable pageable);

    /** Productos activos con stock total menor o igual a su stock mínimo (vista de la BD). */
    @Query(value = """
            select id_producto as idProducto, sku, producto, stock_minimo as stockMinimo, stock_total as stockTotal
            from vw_stock_bajo order by stock_total, producto""", nativeQuery = true)
    List<StockBajoView> alertasStockBajo();

    boolean existsByAlmacenIdAlmacen(Integer idAlmacen);
}
