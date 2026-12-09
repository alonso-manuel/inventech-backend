package pe.edu.inventech.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.inventech.model.Categoria;

import java.util.List;

public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {

    List<Categoria> findAllByOrderByNombreAsc();

    boolean existsByNombre(String nombre);

    boolean existsByNombreAndIdCategoriaNot(String nombre, Integer idCategoria);
}
