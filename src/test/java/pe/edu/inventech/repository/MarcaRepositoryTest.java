package pe.edu.inventech.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import pe.edu.inventech.model.Marca;

import static org.assertj.core.api.Assertions.assertThat;

/** Pruebas de la capa de datos de marcas. Cada prueba se revierte al terminar (rollback). */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class MarcaRepositoryTest {

    @Autowired
    private MarcaRepository marcaRepository;

    private Marca nueva(String nombre) {
        Marca m = new Marca();
        m.setNombre(nombre);
        return m;
    }

    @Test
    @DisplayName("Insertar: guarda una marca y le asigna id")
    void insertar() {
        Marca guardada = marcaRepository.saveAndFlush(nueva("Marca Test Insertar"));

        assertThat(guardada.getIdMarca()).isNotNull();
        assertThat(guardada.getActivo()).isTrue();
        assertThat(marcaRepository.existsByNombre("Marca Test Insertar")).isTrue();
    }

    @Test
    @DisplayName("Actualizar: cambia el nombre y el estado")
    void actualizar() {
        Marca guardada = marcaRepository.saveAndFlush(nueva("Marca Test Actualizar"));

        guardada.setNombre("Marca Test Cambiada");
        guardada.setActivo(false);
        marcaRepository.saveAndFlush(guardada);

        Marca leida = marcaRepository.findById(guardada.getIdMarca()).orElseThrow();
        assertThat(leida.getNombre()).isEqualTo("Marca Test Cambiada");
        assertThat(leida.getActivo()).isFalse();
    }

    @Test
    @DisplayName("Eliminar: borra la marca")
    void eliminar() {
        Integer id = marcaRepository.saveAndFlush(nueva("Marca Test Eliminar")).getIdMarca();

        marcaRepository.deleteById(id);
        marcaRepository.flush();

        assertThat(marcaRepository.findById(id)).isEmpty();
    }

    @Test
    @DisplayName("Listar: devuelve las marcas, incluida una nueva")
    void listar() {
        int antes = marcaRepository.findAllByOrderByNombreAsc().size();
        marcaRepository.saveAndFlush(nueva("Marca Test Listar"));

        var marcas = marcaRepository.findAllByOrderByNombreAsc();

        assertThat(marcas).hasSize(antes + 1);
        assertThat(marcas).extracting(Marca::getNombre).contains("Marca Test Listar");
    }
}
