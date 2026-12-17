
package pe.edu.inventech.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.edu.inventech.exception.ReglaNegocioException;
import pe.edu.inventech.model.*;
import pe.edu.inventech.repository.InventarioRepository;
import pe.edu.inventech.repository.MovimientoRepository;
import pe.edu.inventech.repository.UsuarioRepository;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StockServiceTest {

    @Mock
    private InventarioRepository inventarioRepository;

    @Mock
    private MovimientoRepository movimientoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private StockService stockService;

    @Test
    void registrar_EntradaStockNuevo_RetornaMovimiento() {

        Producto producto = new Producto();
        producto.setIdProducto(1);
        producto.setSku("LAP-001");

        Almacen almacen = new Almacen();
        almacen.setIdAlmacen(1);
        almacen.setNombre("Almacen principal");

        Usuario usuario = new Usuario();

        TipoMovimiento entrada = java.util.Arrays.stream(TipoMovimiento.values())
                .filter(TipoMovimiento::esEntrada)
                .findFirst()
                .orElseThrow();

        when(inventarioRepository
                .findByProductoIdProductoAndAlmacenIdAlmacen(1, 1))
                .thenReturn(Optional.empty());

        when(usuarioRepository.getReferenceById(1))
                .thenReturn(usuario);

        when(movimientoRepository.save(any(Movimiento.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Movimiento resultado = stockService.registrar(
                producto,
                almacen,
                entrada,
                10,
                new BigDecimal("100.00"),
                "Compra",
                1,
                null
        );

        assertNotNull(resultado);
        assertEquals(0, resultado.getStockAnterior());
        assertEquals(10, resultado.getStockResultante());

        verify(inventarioRepository).save(any(Inventario.class));
        verify(movimientoRepository).save(any(Movimiento.class));
    }

    @Test
    void registrar_SalidaStockInsuficiente_LanzaExcepcion() {

        Producto producto = new Producto();
        producto.setIdProducto(1);
        producto.setSku("LAP-001");

        Almacen almacen = new Almacen();
        almacen.setIdAlmacen(1);
        almacen.setNombre("Almacen principal");

        Inventario inventario = new Inventario();
        inventario.setProducto(producto);
        inventario.setAlmacen(almacen);
        inventario.setStock(2);

        TipoMovimiento salida = java.util.Arrays.stream(TipoMovimiento.values())
                .filter(tipo -> !tipo.esEntrada())
                .findFirst()
                .orElseThrow();

        when(inventarioRepository
                .findByProductoIdProductoAndAlmacenIdAlmacen(1, 1))
                .thenReturn(Optional.of(inventario));

        assertThrows(ReglaNegocioException.class,
                () -> stockService.registrar(
                        producto,
                        almacen,
                        salida,
                        5,
                        new BigDecimal("100.00"),
                        "Salida",
                        1,
                        null
                ));

        verify(inventarioRepository, never()).save(any(Inventario.class));
        verify(movimientoRepository, never()).save(any(Movimiento.class));
    }


    @Test
    void registrar_SalidaStockSuficiente_ActualizaInventarioYOrigen() {

        Producto producto = new Producto();
        producto.setIdProducto(1);
        producto.setSku("LAP-001");

        Almacen almacen = new Almacen();
        almacen.setIdAlmacen(1);
        almacen.setNombre("Almacen principal");

        Inventario inventario = new Inventario();
        inventario.setProducto(producto);
        inventario.setAlmacen(almacen);
        inventario.setStock(10);

        TipoMovimiento salida = java.util.Arrays.stream(TipoMovimiento.values())
                .filter(tipo -> !tipo.esEntrada())
                .findFirst()
                .orElseThrow();

        Usuario usuario = new Usuario();

        when(inventarioRepository
                .findByProductoIdProductoAndAlmacenIdAlmacen(1, 1))
                .thenReturn(Optional.of(inventario));

        when(usuarioRepository.getReferenceById(1)).thenReturn(usuario);

        when(movimientoRepository.save(any(Movimiento.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Movimiento resultado = stockService.registrar(
                producto, almacen, salida, 3,
                new BigDecimal("100.00"),
                "Salida de prueba", 1,
                movimiento -> movimiento.setMotivo("Origen probado")
        );

        assertEquals(7, inventario.getStock());
        assertEquals(10, resultado.getStockAnterior());
        assertEquals(7, resultado.getStockResultante());
        assertEquals("Origen probado", resultado.getMotivo());

        verify(inventarioRepository).save(inventario);
        verify(movimientoRepository).save(any(Movimiento.class));
    }

}
