package pe.edu.inventech.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.inventech.model.Rol;

import java.util.Optional;

public interface RolRepository extends JpaRepository<Rol, Integer> {

    Optional<Rol> findByNombre(String nombre);
}
