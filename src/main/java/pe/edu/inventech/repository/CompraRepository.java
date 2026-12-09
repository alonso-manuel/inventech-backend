package pe.edu.inventech.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.inventech.model.Compra;
import pe.edu.inventech.model.EstadoCompra;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CompraRepository extends JpaRepository<Compra, Integer> {

    boolean existsByProveedorIdProveedorAndTipoComprobanteIdTipoComprobanteAndNumeroComprobante(
            Integer idProveedor, Integer idTipoComprobante, String numeroComprobante);

    boolean existsByProveedorIdProveedor(Integer idProveedor);

    boolean existsByAlmacenIdAlmacen(Integer idAlmacen);

    /** Listado paginado con filtros opcionales (fechas inclusivas). */
    @Query(value = """
            select c from Compra c join fetch c.proveedor pr join fetch c.tipoComprobante
            join fetch c.almacen join fetch c.usuario
            where (:idProveedor is null or pr.idProveedor = :idProveedor)
              and (:estado is null or c.estado = :estado)
              and (:desde is null or c.fechaCompra >= :desde)
              and (:hasta is null or c.fechaCompra <= :hasta)""",
            countQuery = """
            select count(c) from Compra c join c.proveedor pr
            where (:idProveedor is null or pr.idProveedor = :idProveedor)
              and (:estado is null or c.estado = :estado)
              and (:desde is null or c.fechaCompra >= :desde)
              and (:hasta is null or c.fechaCompra <= :hasta)""")
    Page<Compra> buscar(@Param("idProveedor") Integer idProveedor,
                        @Param("estado") EstadoCompra estado,
                        @Param("desde") LocalDate desde,
                        @Param("hasta") LocalDate hasta,
                        Pageable pageable);

    /** Total de cada compra (suma de cantidad x costo), para el listado. */
    @Query("""
            select d.compra.idCompra, sum(d.cantidad * d.costoUnitario) from DetalleCompra d
            where d.compra.idCompra in :ids group by d.compra.idCompra""")
    List<Object[]> totales(@Param("ids") Collection<Integer> ids);

    /** Detalle completo de la compra con sus líneas y productos. */
    @Query("""
            select c from Compra c join fetch c.proveedor join fetch c.tipoComprobante
            join fetch c.almacen join fetch c.usuario
            left join fetch c.detalles d left join fetch d.producto
            where c.idCompra = :id""")
    Optional<Compra> buscarDetalle(@Param("id") Integer id);
}
