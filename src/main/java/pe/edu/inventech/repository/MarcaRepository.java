package pe.edu.inventech.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.inventech.model.Marca;

import java.util.List;

public interface MarcaRepository extends JpaRepository<Marca, Integer> {

    List<Marca> findAllByOrderByNombreAsc();

    boolean existsByNombre(String nombre);

    boolean existsByNombreAndIdMarcaNot(String nombre, Integer idMarca);
}
