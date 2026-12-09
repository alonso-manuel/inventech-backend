package pe.edu.inventech.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.inventech.model.EstadoSalida;
import pe.edu.inventech.model.Salida;
import pe.edu.inventech.model.TipoSalida;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface SalidaRepository extends JpaRepository<Salida, Integer> {

    @Query(value = """
            select s from Salida s join fetch s.almacen a join fetch s.usuario
            where (:tipo is null or s.tipo = :tipo)
              and (:estado is null or s.estado = :estado)
              and (:idAlmacen is null or a.idAlmacen = :idAlmacen)
              and (:desde is null or s.fechaSalida >= :desde)
              and (:hasta is null or s.fechaSalida < :hasta)""",
            countQuery = """
            select count(s) from Salida s join s.almacen a
            where (:tipo is null or s.tipo = :tipo)
              and (:estado is null or s.estado = :estado)
              and (:idAlmacen is null or a.idAlmacen = :idAlmacen)
              and (:desde is null or s.fechaSalida >= :desde)
              and (:hasta is null or s.fechaSalida < :hasta)""")
    Page<Salida> buscar(@Param("tipo") TipoSalida tipo,
                        @Param("estado") EstadoSalida estado,
                        @Param("idAlmacen") Integer idAlmacen,
                        @Param("desde") LocalDateTime desde,
                        @Param("hasta") LocalDateTime hasta,
                        Pageable pageable);

    /** Unidades totales de cada salida (para el listado). */
    @Query("""
            select d.salida.idSalida, sum(d.cantidad) from DetalleSalida d
            where d.salida.idSalida in :ids group by d.salida.idSalida""")
    List<Object[]> totalUnidades(@Param("ids") Collection<Integer> ids);

    @Query("""
            select s from Salida s join fetch s.almacen join fetch s.usuario
            left join fetch s.detalles d left join fetch d.producto left join fetch d.unidad
            where s.idSalida = :id""")
    Optional<Salida> buscarDetalle(@Param("id") Integer id);
}
