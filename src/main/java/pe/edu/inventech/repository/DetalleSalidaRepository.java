package pe.edu.inventech.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.inventech.model.DetalleSalida;

import java.util.Optional;

public interface DetalleSalidaRepository extends JpaRepository<DetalleSalida, Integer> {

    /** Detalle con su salida, producto y unidad (para registrar una devolución). */
    @Query("""
            select d from DetalleSalida d join fetch d.salida s join fetch s.almacen
            join fetch d.producto left join fetch d.unidad
            where d.idDetalleSalida = :id""")
    Optional<DetalleSalida> buscarCompleto(@Param("id") Integer id);
}
