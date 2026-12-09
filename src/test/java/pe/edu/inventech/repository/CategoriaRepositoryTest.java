package pe.edu.inventech.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import pe.edu.inventech.model.Caracteristica;
import pe.edu.inventech.model.Categoria;
import pe.edu.inventech.model.Subcategoria;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Pruebas de categorías y subcategorías (incluida la plantilla N:M). Se revierten al terminar. */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CategoriaRepositoryTest {

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private SubcategoriaRepository subcategoriaRepository;

    @Autowired
    private CaracteristicaRepository caracteristicaRepository;

    private Categoria nueva(String nombre) {
        Categoria c = new Categoria();
        c.setNombre(nombre);
        return c;
    }

    @Test
    @DisplayName("Insertar: guarda una categoría")
    void insertar() {
        Categoria guardada = categoriaRepository.saveAndFlush(nueva("Categoria Test Insertar"));

        assertThat(guardada.getIdCategoria()).isNotNull();
        assertThat(categoriaRepository.existsByNombre("Categoria Test Insertar")).isTrue();
    }

    @Test
    @DisplayName("Actualizar: cambia el nombre de la categoría")
    void actualizar() {
        Categoria guardada = categoriaRepository.saveAndFlush(nueva("Categoria Test Actualizar"));

        guardada.setNombre("Categoria Test Cambiada");
        categoriaRepository.saveAndFlush(guardada);

        assertThat(categoriaRepository.findById(guardada.getIdCategoria()).orElseThrow().getNombre())
                .isEqualTo("Categoria Test Cambiada");
    }

    @Test
    @DisplayName("Eliminar: borra una categoría sin subcategorías")
    void eliminar() {
        Integer id = categoriaRepository.saveAndFlush(nueva("Categoria Test Eliminar")).getIdCategoria();

        categoriaRepository.deleteById(id);
        categoriaRepository.flush();

        assertThat(categoriaRepository.findById(id)).isEmpty();
    }

    @Test
    @DisplayName("Listar: devuelve las categorías, incluida una nueva")
    void listar() {
        int antes = categoriaRepository.findAllByOrderByNombreAsc().size();
        categoriaRepository.saveAndFlush(nueva("Categoria Test Listar"));

        assertThat(categoriaRepository.findAllByOrderByNombreAsc()).hasSize(antes + 1);
    }

    @Test
    @DisplayName("Subcategoría: se guarda con su plantilla de características (N:M) y se lee con JOIN FETCH")
    void subcategoriaConPlantilla() {
        Categoria categoria = categoriaRepository.saveAndFlush(nueva("Categoria Test Plantilla"));
        List<Caracteristica> caracteristicas = caracteristicaRepository.findAllByOrderByNombreAsc()
                .stream().limit(2).toList();

        Subcategoria s = new Subcategoria();
        s.setCategoria(categoria);
        s.setNombre("Subcategoria Test");
        s.getCaracteristicas().addAll(caracteristicas);
        Integer id = subcategoriaRepository.saveAndFlush(s).getIdSubcategoria();

        Subcategoria leida = subcategoriaRepository.buscarConPlantilla(id).orElseThrow();
        assertThat(leida.getCategoria().getNombre()).isEqualTo("Categoria Test Plantilla");
        assertThat(leida.getCaracteristicas()).hasSize(caracteristicas.size());
        assertThat(subcategoriaRepository.existsByCategoriaIdCategoria(categoria.getIdCategoria())).isTrue();
    }
}
