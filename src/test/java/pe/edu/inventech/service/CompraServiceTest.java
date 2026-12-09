package pe.edu.inventech.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.inventech.dto.AnulacionRequest;
import pe.edu.inventech.dto.CompraRequest;
import pe.edu.inventech.dto.CompraResponse;
import pe.edu.inventech.dto.DetalleCompraRequest;
import pe.edu.inventech.exception.ReglaNegocioException;
import pe.edu.inventech.model.*;
import pe.edu.inventech.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Pruebas de la lógica transaccional de compras (stock, series y kardex).
 * @Transactional en la clase: al terminar cada prueba se revierte todo y la BD queda igual.
 */
@SpringBootTest
@Transactional
class CompraServiceTest {

    private static final int ID_USUARIO_ADMIN = 1;

    @Autowired private CompraService compraService;
    @Autowired private ProductoRepository productoRepository;
    @Autowired private AlmacenRepository almacenRepository;
    @Autowired private ProveedorRepository proveedorRepository;
    @Autowired private TipoComprobanteRepository tipoComprobanteRepository;
    @Autowired private InventarioRepository inventarioRepository;
    @Autowired private UnidadSerieRepository unidadSerieRepository;
    @Autowired private MovimientoRepository movimientoRepository;
    @Autowired private CompraRepository compraRepository;

    private Producto producto;
    private Almacen almacen;
    private Proveedor proveedor;
    private TipoComprobante tipo;

    @BeforeEach
    void setUp() {
        producto = productoRepository.buscar(null, null, null, null, true, PageRequest.of(0, 50))
                .stream().filter(Producto::getControlaSerie).findFirst().orElseThrow();
        almacen = almacenRepository.findAllByOrderByNombreAsc().stream()
                .filter(Almacen::getActivo).findFirst().orElseThrow();
        proveedor = proveedorRepository.listar(null).stream()
                .filter(Proveedor::getActivo).findFirst().orElseThrow();
        tipo = tipoComprobanteRepository.findAllByOrderByIdTipoComprobanteAsc().getFirst();
    }

    private CompraRequest compra(String numero, List<String> series) {
        DetalleCompraRequest linea = new DetalleCompraRequest(producto.getIdProducto(), series.size(),
                new BigDecimal("250.00"), series);
        return new CompraRequest(proveedor.getIdProveedor(), tipo.getIdTipoComprobante(), numero,
                LocalDate.now(), "USD", new BigDecimal("3.7500"), almacen.getIdAlmacen(), "Prueba", List.of(linea));
    }

    private int stockActual() {
        return inventarioRepository.findByProductoIdProductoAndAlmacenIdAlmacen(
                        producto.getIdProducto(), almacen.getIdAlmacen())
                .map(Inventario::getStock).orElse(0);
    }

    @Test
    @DisplayName("Registrar: suma stock, crea las unidades con serie y escribe el kardex")
    void registrarCompra() {
        int antes = stockActual();

        CompraResponse r = compraService.registrar(compra("T-TEST-0001", List.of("SN-TEST-A1", "sn-test-a2")),
                ID_USUARIO_ADMIN);

        assertThat(r.estado()).isEqualTo("REGISTRADA");
        assertThat(r.total()).isEqualByComparingTo("500.00");
        assertThat(r.detalles().getFirst().series()).containsExactlyInAnyOrder("SN-TEST-A1", "SN-TEST-A2");
        assertThat(stockActual()).isEqualTo(antes + 2);
        assertThat(unidadSerieRepository.listarPorCompra(r.idCompra()))
                .hasSize(2).allMatch(u -> u.getEstado() == EstadoUnidad.DISPONIBLE);

        List<Movimiento> kardex = movimientoRepository.findByIdCompraOrderByIdMovimientoAsc(r.idCompra());
        assertThat(kardex).hasSize(1);
        assertThat(kardex.getFirst().getTipo()).isEqualTo(TipoMovimiento.ENTRADA_COMPRA);
        assertThat(kardex.getFirst().getStockResultante()).isEqualTo(antes + 2);
        assertThat(kardex.getFirst().getCostoUnitario()).isEqualByComparingTo("937.50"); // 250 USD x 3.75
    }

    @Test
    @DisplayName("Serie repetida en la misma compra: se rechaza y no se guarda nada")
    void serieRepetidaEnLaCompra() {
        int antes = stockActual();
        long comprasAntes = compraRepository.count();

        assertThatThrownBy(() -> compraService.registrar(
                compra("T-TEST-0002", List.of("SN-TEST-B1", "SN-TEST-B1")), ID_USUARIO_ADMIN))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("repetidos");

        assertThat(stockActual()).isEqualTo(antes);
        assertThat(compraRepository.count()).isEqualTo(comprasAntes);
    }

    @Test
    @DisplayName("Serie ya registrada en otra compra: 409 y el stock no cambia")
    void serieYaRegistrada() {
        compraService.registrar(compra("T-TEST-0003", List.of("SN-TEST-C1")), ID_USUARIO_ADMIN);
        int despuesDeLaPrimera = stockActual();
        long comprasAntes = compraRepository.count();

        assertThatThrownBy(() -> compraService.registrar(
                compra("T-TEST-0004", List.of("SN-TEST-C2", "SN-TEST-C1")), ID_USUARIO_ADMIN))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("ya están registradas");

        assertThat(stockActual()).isEqualTo(despuesDeLaPrimera);
        assertThat(compraRepository.count()).isEqualTo(comprasAntes);
    }

    @Test
    @DisplayName("Anular: retira el stock, da de baja las unidades y registra el ajuste en el kardex")
    void anularCompra() {
        int antes = stockActual();
        CompraResponse r = compraService.registrar(compra("T-TEST-0005", List.of("SN-TEST-D1", "SN-TEST-D2")),
                ID_USUARIO_ADMIN);

        CompraResponse anulada = compraService.anular(r.idCompra(), new AnulacionRequest("Error de digitación"),
                ID_USUARIO_ADMIN);

        assertThat(anulada.estado()).isEqualTo("ANULADA");
        assertThat(stockActual()).isEqualTo(antes);
        assertThat(unidadSerieRepository.listarPorCompra(r.idCompra()))
                .allMatch(u -> u.getEstado() == EstadoUnidad.BAJA);
        assertThat(movimientoRepository.findByIdCompraOrderByIdMovimientoAsc(r.idCompra()))
                .extracting(Movimiento::getTipo)
                .containsExactly(TipoMovimiento.ENTRADA_COMPRA, TipoMovimiento.AJUSTE_NEGATIVO);
        assertThatThrownBy(() -> compraService.anular(r.idCompra(), new AnulacionRequest("otra vez"),
                ID_USUARIO_ADMIN)).isInstanceOf(ReglaNegocioException.class);
    }
}
