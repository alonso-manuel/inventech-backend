package pe.edu.inventech.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import pe.edu.inventech.model.Rol;
import pe.edu.inventech.model.Usuario;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pruebas de la capa de datos (rúbrica: insertar, actualizar, eliminar y listar).
 * Se ejecutan contra InventechDB (SQL Server). @DataJpaTest abre una transacción por prueba
 * y la revierte (rollback) al terminar, así que los datos de prueba no quedan guardados.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UsuarioRepositoryTest {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RolRepository rolRepository;

    private Rol rolAlmacenero;

    @BeforeEach
    void setUp() {
        rolAlmacenero = rolRepository.findByNombre("ALMACENERO").orElseThrow();
    }

    private Usuario nuevoUsuario(String email) {
        Usuario u = new Usuario();
        u.setNombres("Usuario");
        u.setApellidos("De Prueba");
        u.setEmail(email);
        u.setPasswordHash("$2a$10$abcdefghijklmnopqrstuuJ8YQ3n1x0p6k0Zt9Yb2bq7Qe5c1a2b3c");
        u.setRol(rolAlmacenero);
        return u;
    }

    @Test
    @DisplayName("Insertar: guarda un usuario y le asigna id, fecha de creación y activo = true")
    void insertar() {
        Usuario guardado = usuarioRepository.saveAndFlush(nuevoUsuario("test.insertar@inventech.pe"));

        assertThat(guardado.getIdUsuario()).isNotNull();
        assertThat(guardado.getFechaCreacion()).isNotNull();
        assertThat(guardado.getActivo()).isTrue();
        assertThat(usuarioRepository.existsByEmail("test.insertar@inventech.pe")).isTrue();
    }

    @Test
    @DisplayName("Actualizar: modifica los datos de un usuario existente")
    void actualizar() {
        Usuario guardado = usuarioRepository.saveAndFlush(nuevoUsuario("test.actualizar@inventech.pe"));

        guardado.setNombres("Nombre Cambiado");
        guardado.setActivo(false);
        usuarioRepository.saveAndFlush(guardado);

        Usuario leido = usuarioRepository.findById(guardado.getIdUsuario()).orElseThrow();
        assertThat(leido.getNombres()).isEqualTo("Nombre Cambiado");
        assertThat(leido.getActivo()).isFalse();
    }

    @Test
    @DisplayName("Eliminar: borra el usuario y ya no se encuentra por id")
    void eliminar() {
        Usuario guardado = usuarioRepository.saveAndFlush(nuevoUsuario("test.eliminar@inventech.pe"));
        Integer id = guardado.getIdUsuario();

        usuarioRepository.deleteById(id);
        usuarioRepository.flush();

        assertThat(usuarioRepository.findById(id)).isEmpty();
    }

    @Test
    @DisplayName("Listar: devuelve los usuarios con su rol, incluido uno recién insertado")
    void listar() {
        int antes = usuarioRepository.listarConRol().size();
        usuarioRepository.saveAndFlush(nuevoUsuario("test.listar@inventech.pe"));

        List<Usuario> usuarios = usuarioRepository.listarConRol();

        assertThat(usuarios).hasSize(antes + 1);
        assertThat(usuarios).allSatisfy(u -> assertThat(u.getRol().getNombre()).isNotBlank());
    }

    @Test
    @DisplayName("Buscar por correo: encuentra al administrador con su rol (lo usa el login)")
    void buscarPorEmail() {
        Optional<Usuario> admin = usuarioRepository.findByEmail("admin@inventech.pe");

        assertThat(admin).isPresent();
        assertThat(admin.get().getRol().getNombre()).isEqualTo("ADMIN");
        assertThat(admin.get().getPasswordHash()).startsWith("$2");
    }
}
