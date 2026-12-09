package pe.edu.inventech.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.inventech.model.Subcategoria;

import java.util.List;
import java.util.Optional;

public interface SubcategoriaRepository extends JpaRepository<Subcategoria, Integer> {

    /** Lista con su categoría (JOIN FETCH). Si idCategoria es null, trae todas. */
    @Query("""
            select s from Subcategoria s join fetch s.categoria c
            where (:idCategoria is null or c.idCategoria = :idCategoria)
            order by c.nombre, s.nombre""")
    List<Subcategoria> listar(@Param("idCategoria") Integer idCategoria);

    /** Detalle con su categoría y la plantilla de características. */
    @Query("""
            select s from Subcategoria s join fetch s.categoria
            left join fetch s.caracteristicas
            where s.idSubcategoria = :id""")
    Optional<Subcategoria> buscarConPlantilla(@Param("id") Integer id);

    boolean existsByCategoriaIdCategoria(Integer idCategoria);

    boolean existsByCategoriaIdCategoriaAndNombre(Integer idCategoria, String nombre);

    boolean existsByCategoriaIdCategoriaAndNombreAndIdSubcategoriaNot(Integer idCategoria, String nombre,
                                                                     Integer idSubcategoria);
}
