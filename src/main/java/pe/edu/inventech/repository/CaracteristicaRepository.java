package pe.edu.inventech.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.inventech.model.Caracteristica;

import java.util.List;

public interface CaracteristicaRepository extends JpaRepository<Caracteristica, Integer> {

    List<Caracteristica> findAllByOrderByNombreAsc();

    boolean existsByNombre(String nombre);

    boolean existsByNombreAndIdCaracteristicaNot(String nombre, Integer idCaracteristica);

    /** ¿Alguna subcategoría usa esta característica en su plantilla? */
    @Query("select case when count(s) > 0 then true else false end from Subcategoria s join s.caracteristicas c where c.idCaracteristica = :id")
    boolean usadaEnPlantilla(@Param("id") Integer idCaracteristica);

    /** ¿Algún producto tiene un valor para esta característica? */
    @Query("select case when count(pc) > 0 then true else false end from ProductoCaracteristica pc where pc.caracteristica.idCaracteristica = :id")
    boolean usadaEnProducto(@Param("id") Integer idCaracteristica);
}
