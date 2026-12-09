package pe.edu.inventech.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.inventech.model.Almacen;

import java.util.List;

public interface AlmacenRepository extends JpaRepository<Almacen, Integer> {

    List<Almacen> findAllByOrderByNombreAsc();

    boolean existsByNombre(String nombre);

    boolean existsByNombreAndIdAlmacenNot(String nombre, Integer idAlmacen);
}
