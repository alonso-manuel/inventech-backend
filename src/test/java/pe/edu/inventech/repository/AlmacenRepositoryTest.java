package pe.edu.inventech.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import pe.edu.inventech.model.Almacen;

import static org.assertj.core.api.Assertions.assertThat;

/** Pruebas de la capa de datos de almacenes. Cada prueba se revierte al terminar. */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class AlmacenRepositoryTest {

    @Autowired
    private AlmacenRepository almacenRepository;

    private Almacen nuevo(String nombre) {
        Almacen a = new Almacen();
        a.setNombre(nombre);
        a.setDireccion("Av. Prueba 123, Lima");
        return a;
    }

    @Test
    @DisplayName("Insertar: guarda un almacén")
    void insertar() {
        Almacen guardado = almacenRepository.saveAndFlush(nuevo("Almacen Test Insertar"));

        assertThat(guardado.getIdAlmacen()).isNotNull();
        assertThat(guardado.getActivo()).isTrue();
        assertThat(almacenRepository.existsByNombre("Almacen Test Insertar")).isTrue();
    }

    @Test
    @DisplayName("Actualizar: cambia la dirección y el estado")
    void actualizar() {
        Almacen guardado = almacenRepository.saveAndFlush(nuevo("Almacen Test Actualizar"));

        guardado.setDireccion("Nueva dirección");
        guardado.setActivo(false);
        almacenRepository.saveAndFlush(guardado);

        Almacen leido = almacenRepository.findById(guardado.getIdAlmacen()).orElseThrow();
        assertThat(leido.getDireccion()).isEqualTo("Nueva dirección");
        assertThat(leido.getActivo()).isFalse();
    }

    @Test
    @DisplayName("Eliminar: borra un almacén sin stock")
    void eliminar() {
        Integer id = almacenRepository.saveAndFlush(nuevo("Almacen Test Eliminar")).getIdAlmacen();

        almacenRepository.deleteById(id);
        almacenRepository.flush();

        assertThat(almacenRepository.findById(id)).isEmpty();
    }

    @Test
    @DisplayName("Listar: devuelve los almacenes, incluido uno nuevo")
    void listar() {
        int antes = almacenRepository.findAllByOrderByNombreAsc().size();
        almacenRepository.saveAndFlush(nuevo("Almacen Test Listar"));

        assertThat(almacenRepository.findAllByOrderByNombreAsc())
                .hasSize(antes + 1)
                .extracting(Almacen::getNombre).contains("Almacen Test Listar");
    }
}
