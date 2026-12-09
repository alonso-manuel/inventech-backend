package pe.edu.inventech.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.inventech.dto.*;
import pe.edu.inventech.exception.ReglaNegocioException;
import pe.edu.inventech.model.*;
import pe.edu.inventech.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Recorrido de la fase 5: compra -> salida -> devolución -> traslado -> ajuste,
 * comprobando stock, estado de las unidades y que el kardex cuadre con el inventario.
 * @Transactional: todo se revierte al terminar cada prueba.
 */
@SpringBootTest
@Transactional
class OperacionesServiceTest {

    private static final int ADMIN = 1;

    @Autowired private CompraService compraService;
    @Autowired private SalidaService salidaService;
    @Autowired private DevolucionService devolucionService;
    @Autowired private TrasladoService trasladoService;
    @Autowired private AjusteService ajusteService;
    @Autowired private DashboardService dashboardService;
    @Autowired private ProductoRepository productoRepository;
    @Autowired private AlmacenRepository almacenRepository;
    @Autowired private ProveedorRepository proveedorRepository;
    @Autowired private TipoComprobanteRepository tipoComprobanteRepository;
    @Autowired private InventarioRepository inventarioRepository;
    @Autowired private UnidadSerieRepository unidadSerieRepository;
    @Autowired private MovimientoRepository movimientoRepository;
    @PersistenceContext private EntityManager entityManager;

    private Producto producto;
    private Almacen origen;
    private Almacen destino;
    private List<Integer> unidades;   // 3 unidades compradas en "origen"

    @BeforeEach
    void setUp() {
        producto = productoRepository.buscar(null, null, null, null, true, PageRequest.of(0, 50))
                .stream().filter(Producto::getControlaSerie).findFirst().orElseThrow();
        List<Almacen> almacenes = almacenRepository.findAllByOrderByNombreAsc().stream()
                .filter(Almacen::getActivo).toList();
        origen = almacenes.get(0);
        destino = almacenes.get(1);
        Proveedor proveedor = proveedorRepository.listar(null).getFirst();
        TipoComprobante tipo = tipoComprobanteRepository.findAllByOrderByIdTipoComprobanteAsc().getFirst();

        CompraResponse compra = compraService.registrar(new CompraRequest(proveedor.getIdProveedor(),
                tipo.getIdTipoComprobante(), "T-OPS-0001", LocalDate.now(), "PEN", null, origen.getIdAlmacen(),
                null, List.of(new DetalleCompraRequest(producto.getIdProducto(), 3, new BigDecimal("1000.00"),
                        List.of("OPS-SN-1", "OPS-SN-2", "OPS-SN-3")))), ADMIN);
        unidades = unidadSerieRepository.listarPorCompra(compra.idCompra()).stream()
                .map(UnidadSerie::getIdUnidad).toList();
    }

    private int stock(Almacen a) {
        return inventarioRepository.findByProductoIdProductoAndAlmacenIdAlmacen(producto.getIdProducto(), a.getIdAlmacen())
                .map(Inventario::getStock).orElse(0);
    }

    private EstadoUnidad estado(Integer idUnidad) {
        return unidadSerieRepository.findById(idUnidad).orElseThrow().getEstado();
    }

    /** El último movimiento del kardex debe dejar el mismo stock que la tabla inventario(deberia xd). */
    private void kardexCuadra(Almacen a) {
        Movimiento ultimo = movimientoRepository
                .findFirstByProductoIdProductoAndAlmacenIdAlmacenOrderByIdMovimientoDesc(producto.getIdProducto(),
                        a.getIdAlmacen()).orElseThrow();
        assertThat(ultimo.getStockResultante()).isEqualTo(stock(a));
    }

    private SalidaResponse vender(Integer... ids) {
        return salidaService.registrar(new SalidaRequest("VENTA", origen.getIdAlmacen(), "B001-TEST", "Cliente test",
                null, List.of(new LineaMovimientoRequest(producto.getIdProducto(), ids.length, List.of(ids)))), ADMIN);
    }

    @Test
    @DisplayName("Salida: resta stock, marca las unidades como VENDIDO y el kardex cuadra")
    void salida() {
        int antes = stock(origen);

        SalidaResponse s = vender(unidades.get(0), unidades.get(1));

        assertThat(s.detalles()).hasSize(2);
        assertThat(stock(origen)).isEqualTo(antes - 2);
        assertThat(estado(unidades.get(0))).isEqualTo(EstadoUnidad.VENDIDO);
        assertThat(movimientoRepository.findByIdSalidaOrderByIdMovimientoAsc(s.idSalida()))
                .extracting(Movimiento::getTipo).containsExactly(TipoMovimiento.SALIDA);
        kardexCuadra(origen);
    }

    @Test
    @DisplayName("Salida de una unidad ya vendida: 409 y el stock no cambia")
    void unidadNoDisponible() {
        vender(unidades.get(0));
        int despues = stock(origen);

        assertThatThrownBy(() -> vender(unidades.get(0)))
                .isInstanceOf(ReglaNegocioException.class).hasMessageContaining("no está disponible");
        assertThat(stock(origen)).isEqualTo(despues);
    }

    @Test
    @DisplayName("Devolución REINGRESO: vuelve al stock y la unidad queda DISPONIBLE; no se puede devolver dos veces")
    void devolucion() {
        SalidaResponse s = vender(unidades.get(0));
        int antes = stock(origen);
        Integer idDetalle = s.detalles().getFirst().idDetalleSalida();

        DevolucionResponse d = devolucionService.registrar(new DevolucionRequest(idDetalle, 1, "Cliente desistió",
                "REINGRESO", origen.getIdAlmacen()), ADMIN);

        assertThat(d.destino()).isEqualTo("REINGRESO");
        assertThat(stock(origen)).isEqualTo(antes + 1);
        assertThat(estado(unidades.get(0))).isEqualTo(EstadoUnidad.DISPONIBLE);
        kardexCuadra(origen);
        assertThatThrownBy(() -> devolucionService.registrar(new DevolucionRequest(idDetalle, 1, "otra vez",
                "REINGRESO", origen.getIdAlmacen()), ADMIN))
                .isInstanceOf(ReglaNegocioException.class).hasMessageContaining("devuelta");
    }

    @Test
    @DisplayName("Traslado: resta en el origen, suma en el destino y mueve la unidad; ambos kardex cuadran")
    void traslado() {
        int antesOrigen = stock(origen);
        int antesDestino = stock(destino);

        TrasladoResponse t = trasladoService.registrar(new TrasladoRequest(origen.getIdAlmacen(),
                destino.getIdAlmacen(), "Reposición de tienda",
                List.of(new LineaMovimientoRequest(producto.getIdProducto(), 1, List.of(unidades.get(2))))), ADMIN);

        assertThat(t.detalles()).hasSize(1);
        assertThat(stock(origen)).isEqualTo(antesOrigen - 1);
        assertThat(stock(destino)).isEqualTo(antesDestino + 1);
        assertThat(unidadSerieRepository.findById(unidades.get(2)).orElseThrow().getAlmacen().getIdAlmacen())
                .isEqualTo(destino.getIdAlmacen());
        kardexCuadra(origen);
        kardexCuadra(destino);
        assertThatThrownBy(() -> trasladoService.registrar(new TrasladoRequest(origen.getIdAlmacen(),
                origen.getIdAlmacen(), null, List.of(new LineaMovimientoRequest(producto.getIdProducto(), 1,
                List.of(unidades.get(0))))), ADMIN))
                .isInstanceOf(ReglaNegocioException.class).hasMessageContaining("distintos");
    }

    @Test
    @DisplayName("Ajustes: positivo crea unidades nuevas, negativo da de baja; el kardex cuadra")
    void ajustes() {
        int antes = stock(origen);

        MovimientoResponse positivo = ajusteService.registrar(new AjusteRequest(producto.getIdProducto(),
                origen.getIdAlmacen(), "POSITIVO", 1, "Hallazgo en conteo físico", List.of("OPS-SN-9"), null), ADMIN);
        MovimientoResponse negativo = ajusteService.registrar(new AjusteRequest(producto.getIdProducto(),
                origen.getIdAlmacen(), "NEGATIVO", 1, "Equipo dañado", null, List.of(unidades.get(1))), ADMIN);

        assertThat(positivo.tipo()).isEqualTo("AJUSTE_POSITIVO");
        assertThat(negativo.tipo()).isEqualTo("AJUSTE_NEGATIVO");
        assertThat(negativo.documento()).isEqualTo("Ajuste");
        assertThat(stock(origen)).isEqualTo(antes);
        assertThat(estado(unidades.get(1))).isEqualTo(EstadoUnidad.BAJA);
        kardexCuadra(origen);
    }

    @Test
    @DisplayName("Anular salida: devuelve el stock y las unidades vuelven a DISPONIBLE")
    void anularSalida() {
        int antes = stock(origen);
        SalidaResponse s = vender(unidades.get(0), unidades.get(1));

        SalidaResponse anulada = salidaService.anular(s.idSalida(), new AnulacionRequest("Venta cancelada"), ADMIN);

        assertThat(anulada.estado()).isEqualTo("ANULADA");
        assertThat(stock(origen)).isEqualTo(antes);
        assertThat(estado(unidades.get(0))).isEqualTo(EstadoUnidad.DISPONIBLE);
        kardexCuadra(origen);
    }

    @Test
    @DisplayName("Dashboard: responde con los indicadores")
    void dashboard() {
        entityManager.flush();   // el dashboard usa SQL directo: primero se envían los cambios pendientes
        DashboardResponse r = dashboardService.resumen();

        assertThat(r.productosActivos()).isPositive();
        assertThat(r.unidadesEnStock()).isGreaterThanOrEqualTo(3);
        assertThat(r.valorPorAlmacen()).isNotEmpty();
        assertThat(r.ultimosMovimientos()).isNotEmpty();
    }
}
