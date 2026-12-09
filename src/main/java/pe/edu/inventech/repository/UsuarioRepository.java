package pe.edu.inventech.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.inventech.model.Usuario;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    /** Busca por correo trayendo también el rol en la misma consulta (JOIN FETCH), lo usa el login. */
    @Query("select u from Usuario u join fetch u.rol where u.email = :email")
    Optional<Usuario> findByEmail(@Param("email") String email);

    /** Detalle de un usuario con su rol. */
    @Query("select u from Usuario u join fetch u.rol where u.idUsuario = :id")
    Optional<Usuario> buscarConRol(@Param("id") Integer id);

    /** Lista todos los usuarios con su rol, ordenados por id. */
    @Query("select u from Usuario u join fetch u.rol order by u.idUsuario")
    List<Usuario> listarConRol();

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdUsuarioNot(String email, Integer idUsuario);
}
