package pe.edu.inventech.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import pe.edu.inventech.model.Proveedor;

import static org.assertj.core.api.Assertions.assertThat;

/** Pruebas de la capa de datos de proveedores. Cada prueba se revierte al terminar. */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ProveedorRepositoryTest {

    @Autowired
    private ProveedorRepository proveedorRepository;

    private Proveedor nuevo(String ruc, String razonSocial) {
        Proveedor p = new Proveedor();
        p.setRuc(ruc);
        p.setRazonSocial(razonSocial);
        p.setNombreComercial("TEST");
        p.setEmail("ventas@test.pe");
        return p;
    }

    @Test
    @DisplayName("Insertar: guarda un proveedor")
    void insertar() {
        Proveedor guardado = proveedorRepository.saveAndFlush(nuevo("20999999901", "PROVEEDOR TEST INSERTAR S.A.C."));

        assertThat(guardado.getIdProveedor()).isNotNull();
        assertThat(proveedorRepository.existsByRuc("20999999901")).isTrue();
    }

    @Test
    @DisplayName("Actualizar: cambia la razón social y el teléfono")
    void actualizar() {
        Proveedor guardado = proveedorRepository.saveAndFlush(nuevo("20999999902", "PROVEEDOR TEST ACTUALIZAR"));

        guardado.setRazonSocial("PROVEEDOR TEST CAMBIADO S.A.");
        guardado.setTelefono("987654321");
        proveedorRepository.saveAndFlush(guardado);

        Proveedor leido = proveedorRepository.findById(guardado.getIdProveedor()).orElseThrow();
        assertThat(leido.getRazonSocial()).isEqualTo("PROVEEDOR TEST CAMBIADO S.A.");
        assertThat(leido.getTelefono()).isEqualTo("987654321");
    }

    @Test
    @DisplayName("Eliminar: borra un proveedor sin compras")
    void eliminar() {
        Integer id = proveedorRepository.saveAndFlush(nuevo("20999999903", "PROVEEDOR TEST ELIMINAR")).getIdProveedor();

        proveedorRepository.deleteById(id);
        proveedorRepository.flush();

        assertThat(proveedorRepository.findById(id)).isEmpty();
    }

    @Test
    @DisplayName("Listar: encuentra proveedores por RUC o razón social")
    void listar() {
        proveedorRepository.saveAndFlush(nuevo("20999999904", "PROVEEDOR TEST LISTAR"));

        assertThat(proveedorRepository.listar(null)).extracting(Proveedor::getRuc).contains("20999999904");
        assertThat(proveedorRepository.listar("%20999999904%")).hasSize(1);
        assertThat(proveedorRepository.listar("%test listar%")).hasSize(1);
    }
}
