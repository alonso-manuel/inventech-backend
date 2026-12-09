package pe.edu.inventech.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.inventech.model.Devolucion;

import java.time.LocalDateTime;
import java.util.List;

public interface DevolucionRepository extends JpaRepository<Devolucion, Integer> {

    /** Cantidad ya devuelta de una línea de salida. */
    @Query("select coalesce(sum(d.cantidad), 0) from Devolucion d where d.detalleSalida.idDetalleSalida = :id")
    long cantidadDevuelta(@Param("id") Integer idDetalleSalida);

    /** Cantidad devuelta por cada línea de una salida: [idDetalleSalida, cantidad]. */
    @Query("""
            select d.detalleSalida.idDetalleSalida, sum(d.cantidad) from Devolucion d
            where d.detalleSalida.salida.idSalida = :idSalida group by d.detalleSalida.idDetalleSalida""")
    List<Object[]> devueltoPorLinea(@Param("idSalida") Integer idSalida);

    boolean existsByDetalleSalidaSalidaIdSalida(Integer idSalida);

    @Query(value = """
            select d from Devolucion d join fetch d.detalleSalida ds join fetch ds.salida
            join fetch ds.producto left join fetch ds.unidad join fetch d.almacen join fetch d.usuario
            where (:desde is null or d.fecha >= :desde) and (:hasta is null or d.fecha < :hasta)""",
            countQuery = """
            select count(d) from Devolucion d
            where (:desde is null or d.fecha >= :desde) and (:hasta is null or d.fecha < :hasta)""")
    Page<Devolucion> buscar(@Param("desde") LocalDateTime desde,
                            @Param("hasta") LocalDateTime hasta,
                            Pageable pageable);
}
