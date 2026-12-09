package pe.edu.inventech.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.inventech.model.Traslado;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TrasladoRepository extends JpaRepository<Traslado, Integer> {

    @Query(value = """
            select t from Traslado t join fetch t.almacenOrigen o join fetch t.almacenDestino d join fetch t.usuario
            where (:idAlmacen is null or o.idAlmacen = :idAlmacen or d.idAlmacen = :idAlmacen)
              and (:desde is null or t.fecha >= :desde) and (:hasta is null or t.fecha < :hasta)""",
            countQuery = """
            select count(t) from Traslado t join t.almacenOrigen o join t.almacenDestino d
            where (:idAlmacen is null or o.idAlmacen = :idAlmacen or d.idAlmacen = :idAlmacen)
              and (:desde is null or t.fecha >= :desde) and (:hasta is null or t.fecha < :hasta)""")
    Page<Traslado> buscar(@Param("idAlmacen") Integer idAlmacen,
                          @Param("desde") LocalDateTime desde,
                          @Param("hasta") LocalDateTime hasta,
                          Pageable pageable);

    @Query("""
            select d.traslado.idTraslado, sum(d.cantidad) from DetalleTraslado d
            where d.traslado.idTraslado in :ids group by d.traslado.idTraslado""")
    List<Object[]> totalUnidades(@Param("ids") Collection<Integer> ids);

    @Query("""
            select t from Traslado t join fetch t.almacenOrigen join fetch t.almacenDestino join fetch t.usuario
            left join fetch t.detalles d left join fetch d.producto left join fetch d.unidad
            where t.idTraslado = :id""")
    Optional<Traslado> buscarDetalle(@Param("id") Integer id);
}
