package pe.edu.inventech.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.inventech.model.Proveedor;

import java.util.List;

public interface ProveedorRepository extends JpaRepository<Proveedor, Integer> {

    /** Lista ordenada por razón social. "texto" (opcional) busca en RUC, razón social y nombre comercial. */
    @Query("""
            select p from Proveedor p
            where (:texto is null or p.ruc like :texto or lower(p.razonSocial) like :texto
                   or lower(p.nombreComercial) like :texto)
            order by p.razonSocial""")
    List<Proveedor> listar(@Param("texto") String texto);

    boolean existsByRuc(String ruc);

    boolean existsByRucAndIdProveedorNot(String ruc, Integer idProveedor);
}
