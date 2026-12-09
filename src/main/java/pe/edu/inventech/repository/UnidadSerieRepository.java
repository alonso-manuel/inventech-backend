package pe.edu.inventech.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.inventech.model.EstadoUnidad;
import pe.edu.inventech.model.UnidadSerie;

import java.util.Collection;
import java.util.List;

public interface UnidadSerieRepository extends JpaRepository<UnidadSerie, Integer> {

    /** Series de la lista que ya están registradas para el producto. */
    @Query("select u.numeroSerie from UnidadSerie u where u.producto.idProducto = :idProducto and u.numeroSerie in :series")
    List<String> seriesExistentes(@Param("idProducto") Integer idProducto,
                                  @Param("series") Collection<String> series);

    /** Unidades que ingresaron con una compra (con su detalle). */
    @Query("select u from UnidadSerie u join fetch u.detalleCompra d where d.compra.idCompra = :idCompra order by u.numeroSerie")
    List<UnidadSerie> listarPorCompra(@Param("idCompra") Integer idCompra);

    /** Búsqueda paginada con filtros opcionales. "serie" llega con comodines: %ABC%. */
    @Query(value = """
            select u from UnidadSerie u join fetch u.producto p join fetch u.almacen a
            left join fetch u.detalleCompra
            where (:idProducto is null or p.idProducto = :idProducto)
              and (:idAlmacen is null or a.idAlmacen = :idAlmacen)
              and (:estado is null or u.estado = :estado)
              and (:serie is null or upper(u.numeroSerie) like :serie)""",
            countQuery = """
            select count(u) from UnidadSerie u join u.producto p join u.almacen a
            where (:idProducto is null or p.idProducto = :idProducto)
              and (:idAlmacen is null or a.idAlmacen = :idAlmacen)
              and (:estado is null or u.estado = :estado)
              and (:serie is null or upper(u.numeroSerie) like :serie)""")
    Page<UnidadSerie> buscar(@Param("idProducto") Integer idProducto,
                             @Param("idAlmacen") Integer idAlmacen,
                             @Param("estado") EstadoUnidad estado,
                             @Param("serie") String serie,
                             Pageable pageable);

    long countByProductoIdProductoAndAlmacenIdAlmacenAndEstado(Integer idProducto, Integer idAlmacen,
                                                              EstadoUnidad estado);
}
