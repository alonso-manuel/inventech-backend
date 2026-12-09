package pe.edu.inventech.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import pe.edu.inventech.model.Caracteristica;
import pe.edu.inventech.model.Marca;
import pe.edu.inventech.model.Producto;
import pe.edu.inventech.model.Subcategoria;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pruebas de productos con su ficha técnica (cascade y orphanRemoval) y la búsqueda paginada.
 * Usa una subcategoría, una marca y una característica que ya existen en InventechDB.
 * Cada prueba se revierte al terminar.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ProductoRepositoryTest {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private SubcategoriaRepository subcategoriaRepository;

    @Autowired
    private MarcaRepository marcaRepository;

    @Autowired
    private CaracteristicaRepository caracteristicaRepository;

    private Producto nuevo(String sku) {
        Subcategoria subcategoria = subcategoriaRepository.findAll().getFirst();
        Marca marca = marcaRepository.findAll().getFirst();
        Producto p = new Producto();
        p.setSku(sku);
        p.setNombre("Producto de prueba " + sku);
        p.setSubcategoria(subcategoria);
        p.setMarca(marca);
        p.setModelo("MOD-" + sku);
        p.setGarantiaMeses(12);
        p.setPrecioReferenciaUsd(new BigDecimal("1299.90"));
        p.setStockMinimo(3);
        return p;
    }

    private Caracteristica unaCaracteristica() {
        return caracteristicaRepository.findAll().getFirst();
    }

    @Test
    @DisplayName("Insertar: guarda el producto junto con su ficha técnica (cascade)")
    void insertar() {
        Producto p = nuevo("TEST-INS-001");
        p.agregarCaracteristica(unaCaracteristica(), "Valor de prueba");

        Producto guardado = productoRepository.saveAndFlush(p);

        Producto leido = productoRepository.buscarDetalle(guardado.getIdProducto()).orElseThrow();
        assertThat(leido.getFechaCreacion()).isNotNull();
        assertThat(leido.getCaracteristicas()).hasSize(1);
        assertThat(leido.getCaracteristicas().getFirst().getValor()).isEqualTo("Valor de prueba");
        assertThat(productoRepository.existsBySku("TEST-INS-001")).isTrue();
    }

    @Test
    @DisplayName("Actualizar: cambia precio y el valor de la ficha técnica")
    void actualizar() {
        Producto p = nuevo("TEST-UPD-001");
        p.agregarCaracteristica(unaCaracteristica(), "Valor inicial");
        Integer id = productoRepository.saveAndFlush(p).getIdProducto();

        Producto editar = productoRepository.buscarDetalle(id).orElseThrow();
        editar.setPrecioReferenciaUsd(new BigDecimal("999.00"));
        editar.getCaracteristicas().getFirst().setValor("Valor cambiado");
        productoRepository.saveAndFlush(editar);

        Producto leido = productoRepository.buscarDetalle(id).orElseThrow();
        assertThat(leido.getPrecioReferenciaUsd()).isEqualByComparingTo("999.00");
        assertThat(leido.getCaracteristicas().getFirst().getValor()).isEqualTo("Valor cambiado");
    }

    @Test
    @DisplayName("Eliminar: borra el producto y su ficha técnica")
    void eliminar() {
        Producto p = nuevo("TEST-DEL-001");
        p.agregarCaracteristica(unaCaracteristica(), "Valor");
        Integer id = productoRepository.saveAndFlush(p).getIdProducto();

        productoRepository.deleteById(id);
        productoRepository.flush();

        assertThat(productoRepository.findById(id)).isEmpty();
        assertThat(productoRepository.existsBySku("TEST-DEL-001")).isFalse();
    }

    @Test
    @DisplayName("Listar: la búsqueda paginada encuentra el producto por texto y por marca")
    void listar() {
        Producto p = productoRepository.saveAndFlush(nuevo("TEST-LST-001"));
        PageRequest pagina = PageRequest.of(0, 10, Sort.by("nombre"));

        Page<Producto> porTexto = productoRepository.buscar("%test-lst-001%", null, null, null, null, pagina);
        Page<Producto> porMarca = productoRepository.buscar(null, null, null, p.getMarca().getIdMarca(), true, pagina);
        Page<Producto> todos = productoRepository.buscar(null, null, null, null, null, pagina);

        assertThat(porTexto.getTotalElements()).isEqualTo(1);
        assertThat(porTexto.getContent().getFirst().getSku()).isEqualTo("TEST-LST-001");
        assertThat(porMarca.getTotalElements()).isGreaterThanOrEqualTo(1);
        assertThat(todos.getContent()).hasSizeLessThanOrEqualTo(10);
        assertThat(todos.getTotalElements()).isGreaterThan(1);
    }
}
