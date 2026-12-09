package pe.edu.inventech.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.inventech.model.Producto;

import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    /**
     * Búsqueda paginada con filtros opcionales (un filtro en null no se aplica).
     * "texto" llega en minúsculas y con comodines: %laptop%. Busca en nombre, SKU y modelo.
     */
    @Query(value = """
            select p from Producto p
            join fetch p.subcategoria s join fetch s.categoria c join fetch p.marca m
            where (:texto is null or lower(p.nombre) like :texto or lower(p.sku) like :texto or lower(p.modelo) like :texto)
              and (:idCategoria is null or c.idCategoria = :idCategoria)
              and (:idSubcategoria is null or s.idSubcategoria = :idSubcategoria)
              and (:idMarca is null or m.idMarca = :idMarca)
              and (:activo is null or p.activo = :activo)""",
            countQuery = """
            select count(p) from Producto p
            join p.subcategoria s join s.categoria c join p.marca m
            where (:texto is null or lower(p.nombre) like :texto or lower(p.sku) like :texto or lower(p.modelo) like :texto)
              and (:idCategoria is null or c.idCategoria = :idCategoria)
              and (:idSubcategoria is null or s.idSubcategoria = :idSubcategoria)
              and (:idMarca is null or m.idMarca = :idMarca)
              and (:activo is null or p.activo = :activo)""")
    Page<Producto> buscar(@Param("texto") String texto,
                          @Param("idCategoria") Integer idCategoria,
                          @Param("idSubcategoria") Integer idSubcategoria,
                          @Param("idMarca") Integer idMarca,
                          @Param("activo") Boolean activo,
                          Pageable pageable);

    /** Detalle completo: subcategoría, categoría, marca y ficha técnica en una sola consulta. */
    @Query("""
            select p from Producto p
            join fetch p.subcategoria s join fetch s.categoria join fetch p.marca
            left join fetch p.caracteristicas pc left join fetch pc.caracteristica
            where p.idProducto = :id""")
    Optional<Producto> buscarDetalle(@Param("id") Integer id);

    boolean existsBySku(String sku);

    boolean existsBySkuAndIdProductoNot(String sku, Integer idProducto);

    boolean existsBySubcategoriaIdSubcategoria(Integer idSubcategoria);

    boolean existsByMarcaIdMarca(Integer idMarca);
}
