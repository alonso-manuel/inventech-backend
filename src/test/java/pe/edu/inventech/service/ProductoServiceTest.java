
package pe.edu.inventech.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.*;

import pe.edu.inventech.dto.*;
import pe.edu.inventech.exception.RecursoNoEncontradoException;
import pe.edu.inventech.exception.ReglaNegocioException;
import pe.edu.inventech.model.*;
import pe.edu.inventech.repository.MarcaRepository;
import pe.edu.inventech.repository.ProductoRepository;
import pe.edu.inventech.repository.SubcategoriaRepository;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private SubcategoriaRepository subcategoriaRepository;

    @Mock
    private MarcaRepository marcaRepository;

    @Mock
    private AuditoriaService auditoriaService;

    @InjectMocks
    private ProductoService productoService;


    // =====================================================
    // OBTENER PRODUCTO
    // =====================================================

    @Test
    void obtenerProducto_Existe_RetornaProducto() {

        Integer id = 1;

        Categoria categoria = new Categoria();
        categoria.setIdCategoria(1);
        categoria.setNombre("Computadoras");

        Subcategoria subcategoria = new Subcategoria();
        subcategoria.setIdSubcategoria(1);
        subcategoria.setNombre("Laptops");
        subcategoria.setCategoria(categoria);

        Marca marca = new Marca();
        marca.setIdMarca(1);
        marca.setNombre("Lenovo");

        Producto producto = new Producto();
        producto.setIdProducto(1);
        producto.setSku("LAP-001");
        producto.setNombre("Lenovo ThinkPad");
        producto.setDescripcion("Laptop para trabajo");
        producto.setSubcategoria(subcategoria);
        producto.setMarca(marca);
        producto.setGarantiaMeses(12);
        producto.setPrecioReferenciaUsd(new BigDecimal("850.00"));
        producto.setStockMinimo(5);
        producto.setControlaSerie(true);
        producto.setActivo(true);

        when(productoRepository.buscarDetalle(id))
                .thenReturn(Optional.of(producto));

        ProductoResponse resultado = productoService.obtener(id);

        assertNotNull(resultado);
        assertEquals("Lenovo ThinkPad", resultado.nombre());
        assertEquals("LAP-001", resultado.sku());

        verify(productoRepository).buscarDetalle(id);
    }


    @Test
    void obtenerProducto_NoExiste_LanzaExcepcion() {

        Integer id = 100;

        when(productoRepository.buscarDetalle(id))
                .thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> {
            productoService.obtener(id);
        });

        verify(productoRepository).buscarDetalle(id);
    }


    // =====================================================
    // BUSCAR PRODUCTOS
    // =====================================================

    @Test
    void buscarProductos_ExisteProducto_RetornaPagina() {

        // Crear categoría
        Categoria categoria = new Categoria();
        categoria.setIdCategoria(1);
        categoria.setNombre("Computadoras");

        // Crear subcategoría
        Subcategoria subcategoria = new Subcategoria();
        subcategoria.setIdSubcategoria(1);
        subcategoria.setNombre("Laptops");
        subcategoria.setCategoria(categoria);

        // Crear marca
        Marca marca = new Marca();
        marca.setIdMarca(1);
        marca.setNombre("Lenovo");

        // Crear producto
        Producto producto = new Producto();
        producto.setIdProducto(1);
        producto.setSku("LAP-001");
        producto.setNombre("Lenovo ThinkPad");
        producto.setSubcategoria(subcategoria);
        producto.setMarca(marca);
        producto.setActivo(true);

        // Crear página simulada
        Pageable pageable = PageRequest.of(0, 10, Sort.by("nombre"));

        Page<Producto> paginaProductos =
                new PageImpl<>(List.of(producto), pageable, 1);

        when(productoRepository.buscar(
                isNull(),
                eq(1),
                eq(1),
                eq(1),
                eq(true),
                any(Pageable.class)
        )).thenReturn(paginaProductos);

        // Ejecutar servicio
        PaginaResponse<ProductoResumenResponse> resultado =
                productoService.buscar(null, 1, 1, 1, true, 0, 10);

        // Comprobar resultados
        assertNotNull(resultado);
        assertEquals(1, resultado.contenido().size());
        assertEquals("Lenovo ThinkPad", resultado.contenido().get(0).nombre());
    }


    @Test
    void buscarProductos_TextoVacio_EnviaPatronNull() {

        Pageable pageable = PageRequest.of(0, 10, Sort.by("nombre"));

        Page<Producto> paginaProductos =
                new PageImpl<>(List.of(), pageable, 0);

        when(productoRepository.buscar(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                any(Pageable.class)
        )).thenReturn(paginaProductos);

        PaginaResponse<ProductoResumenResponse> resultado =
                productoService.buscar("", null, null, null, null, 0, 10);

        assertNotNull(resultado);
        assertEquals(0, resultado.contenido().size());

        verify(productoRepository).buscar(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                any(Pageable.class)
        );
    }


    @Test
    void buscarProductos_TextoConEspacios_EnviaPatronNull() {

        Pageable pageable = PageRequest.of(0, 10, Sort.by("nombre"));

        Page<Producto> paginaProductos =
                new PageImpl<>(List.of(), pageable, 0);

        when(productoRepository.buscar(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                any(Pageable.class)
        )).thenReturn(paginaProductos);

        PaginaResponse<ProductoResumenResponse> resultado =
                productoService.buscar("   ", null, null, null, null, 0, 10);

        assertNotNull(resultado);
        assertEquals(0, resultado.contenido().size());

        verify(productoRepository).buscar(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                any(Pageable.class)
        );
    }


    @Test
    void buscarProductos_TextoConEspaciosYMayusculas_NormalizaPatron() {

        Pageable pageable = PageRequest.of(0, 10, Sort.by("nombre"));

        Page<Producto> paginaProductos =
                new PageImpl<>(List.of(), pageable, 0);

        when(productoRepository.buscar(
                eq("%laptop%"),
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                any(Pageable.class)
        )).thenReturn(paginaProductos);

        PaginaResponse<ProductoResumenResponse> resultado =
                productoService.buscar(" LAPTOP ", null, null, null, null, 0, 10);

        assertNotNull(resultado);
        assertEquals(0, resultado.contenido().size());

        verify(productoRepository).buscar(
                eq("%laptop%"),
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                any(Pageable.class)
        );
    }


    // =====================================================
    // CREAR PRODUCTO
    // =====================================================

    @Test
    void crearProducto_Valido_RetornaProducto() {

        ProductoRequest request = new ProductoRequest(
                "LAP-002",
                "Lenovo IdeaPad",
                "Laptop para estudiantes",
                1,
                1,
                "IdeaPad 3",
                null,
                null,
                12,
                new BigDecimal("750.00"),
                5,
                true,
                true,
                List.of()
        );

        // Simular que el SKU no existe
        when(productoRepository.existsBySku("LAP-002"))
                .thenReturn(false);

        // Crear categoría
        Categoria categoria = new Categoria();
        categoria.setIdCategoria(1);
        categoria.setNombre("Computadoras");

        // Crear subcategoría
        Subcategoria subcategoria = new Subcategoria();
        subcategoria.setIdSubcategoria(1);
        subcategoria.setNombre("Laptops");
        subcategoria.setCategoria(categoria);

        // Crear marca
        Marca marca = new Marca();
        marca.setIdMarca(1);
        marca.setNombre("Lenovo");

        // Simular búsqueda de subcategoría y marca
        when(subcategoriaRepository.findById(1))
                .thenReturn(Optional.of(subcategoria));

        when(marcaRepository.findById(1))
                .thenReturn(Optional.of(marca));

        // Simular guardado
        when(productoRepository.save(any(Producto.class)))
                .thenAnswer(invocation -> {
                    Producto guardado = invocation.getArgument(0);
                    guardado.setIdProducto(10);
                    return guardado;
                });

        // Ejecutar servicio
        ProductoResponse resultado = productoService.crear(request, 1);

        // Comprobar resultados
        assertNotNull(resultado);
        assertEquals("LAP-002", resultado.sku());
        assertEquals("Lenovo IdeaPad", resultado.nombre());

        // Verificar guardado
        verify(productoRepository).save(any(Producto.class));

        // Verificar auditoría
        verify(auditoriaService).registrarOperacion(
                1,
                AuditoriaService.CREAR,
                "producto",
                10,
                "Producto creado: LAP-002"
        );
    }


    @Test
    void crearProducto_ActivoNull_RetornaProducto() {

        ProductoRequest request = new ProductoRequest(
                "LAP-002",
                "Lenovo IdeaPad",
                "Laptop para estudiantes",
                1,
                1,
                "IdeaPad 3",
                null,
                null,
                12,
                new BigDecimal("750.00"),
                5,
                true,
                null,
                List.of()
        );

        when(productoRepository.existsBySku("LAP-002"))
                .thenReturn(false);

        Categoria categoria = new Categoria();
        categoria.setIdCategoria(1);
        categoria.setNombre("Computadoras");

        Subcategoria subcategoria = new Subcategoria();
        subcategoria.setIdSubcategoria(1);
        subcategoria.setNombre("Laptops");
        subcategoria.setCategoria(categoria);

        Marca marca = new Marca();
        marca.setIdMarca(1);
        marca.setNombre("Lenovo");

        when(subcategoriaRepository.findById(1))
                .thenReturn(Optional.of(subcategoria));

        when(marcaRepository.findById(1))
                .thenReturn(Optional.of(marca));

        when(productoRepository.save(any(Producto.class)))
                .thenAnswer(invocation -> {
                    Producto guardado = invocation.getArgument(0);
                    guardado.setIdProducto(10);
                    return guardado;
                });

        ProductoResponse resultado = productoService.crear(request, 1);

        assertNotNull(resultado);
        assertEquals("LAP-002", resultado.sku());

        verify(productoRepository).save(any(Producto.class));
    }


    @Test
    void crearProducto_SkuDuplicado_LanzaExcepcion() {

        ProductoRequest request = new ProductoRequest(
                "LAP-002",
                "Lenovo IdeaPad",
                "Laptop para estudiantes",
                1,
                1,
                "IdeaPad 3",
                null,
                null,
                12,
                new BigDecimal("750.00"),
                5,
                true,
                true,
                List.of()
        );

        // Simular que el SKU ya existe
        when(productoRepository.existsBySku("LAP-002"))
                .thenReturn(true);

        // Comprobar excepción
        assertThrows(ReglaNegocioException.class, () -> {
            productoService.crear(request, 1);
        });

        // Verificar consulta
        verify(productoRepository).existsBySku("LAP-002");

        // Verificar que NO guardó
        verify(productoRepository, never()).save(any(Producto.class));
    }

    @Test
    void crearProducto_SubcategoriaNoExiste_LanzaExcepcion() {

        ProductoRequest request = new ProductoRequest(
                "LAP-003",
                "Lenovo IdeaPad",
                "Laptop para estudiantes",
                99,
                1,
                "IdeaPad 3",
                null,
                null,
                12,
                new BigDecimal("750.00"),
                5,
                true,
                true,
                List.of()
        );

        // Simular que el SKU no existe
        when(productoRepository.existsBySku("LAP-003"))
                .thenReturn(false);

        // Simular que la subcategoría no existe
        when(subcategoriaRepository.findById(99))
                .thenReturn(Optional.empty());

        // Comprobar que lanza la excepción
        assertThrows(RecursoNoEncontradoException.class, () -> {
            productoService.crear(request, 1);
        });

        // Verificar que buscó la subcategoría
        verify(subcategoriaRepository).findById(99);

        // Verificar que NO guardó el producto
        verify(productoRepository, never()).save(any(Producto.class));

        // Verificar que NO registró auditoría
        verify(auditoriaService, never()).registrarOperacion(
                anyInt(),
                anyString(),
                anyString(),
                anyInt(),
                anyString()
        );
    }

    @Test
    void crearProducto_MarcaNoExiste_LanzaExcepcion() {

        ProductoRequest request = new ProductoRequest(
                "LAP-004",
                "Lenovo IdeaPad",
                "Laptop para estudiantes",
                1,
                99,
                "IdeaPad 3",
                null,
                null,
                12,
                new BigDecimal("750.00"),
                5,
                true,
                true,
                List.of()
        );

        // Simular que el SKU no existe
        when(productoRepository.existsBySku("LAP-004"))
                .thenReturn(false);

        // Simular que la subcategoría sí existe
        Subcategoria subcategoria = new Subcategoria();
        subcategoria.setIdSubcategoria(1);
        subcategoria.setNombre("Laptops");

        when(subcategoriaRepository.findById(1))
                .thenReturn(Optional.of(subcategoria));

        // Simular que la marca no existe
        when(marcaRepository.findById(99))
                .thenReturn(Optional.empty());

        // Comprobar que lanza la excepción
        assertThrows(RecursoNoEncontradoException.class, () -> {
            productoService.crear(request, 1);
        });

        // Verificar búsqueda de subcategoría y marca
        verify(subcategoriaRepository).findById(1);
        verify(marcaRepository).findById(99);

        // Verificar que NO guardó el producto
        verify(productoRepository, never()).save(any(Producto.class));

        // Verificar que NO registró auditoría
        verify(auditoriaService, never()).registrarOperacion(
                anyInt(),
                anyString(),
                anyString(),
                anyInt(),
                anyString()
        );
    }

    @Test
    void crearProducto_CaracteristicaRepetida_LanzaExcepcion() {

        ProductoRequest request = new ProductoRequest(
                "LAP-005",
                "Lenovo IdeaPad",
                "Laptop para estudiantes",
                1,
                1,
                "IdeaPad 3",
                null,
                null,
                12,
                new BigDecimal("750.00"),
                5,
                true,
                true,
                List.of(
                        new ValorCaracteristicaRequest(1, "Intel Core i7"),
                        new ValorCaracteristicaRequest(1, "Intel Core i9")
                )
        );

        // Simular que el SKU no existe
        when(productoRepository.existsBySku("LAP-005"))
                .thenReturn(false);

        // Crear subcategoría
        Subcategoria subcategoria = new Subcategoria();
        subcategoria.setIdSubcategoria(1);
        subcategoria.setNombre("Laptops");

        // Crear característica permitida
        Caracteristica caracteristica = new Caracteristica();
        caracteristica.setIdCaracteristica(1);
        caracteristica.setNombre("Procesador");

        subcategoria.setCaracteristicas(
                new HashSet<>(List.of(caracteristica))
        );

        // Simular búsqueda de subcategoría y marca
        when(subcategoriaRepository.findById(1))
                .thenReturn(Optional.of(subcategoria));

        when(marcaRepository.findById(1))
                .thenReturn(Optional.of(new Marca()));

        // Comprobar excepción
        assertThrows(ReglaNegocioException.class, () -> {
            productoService.crear(request, 1);
        });

        // Verificar que no guardó
        verify(productoRepository, never()).save(any(Producto.class));

        // Verificar que no registró auditoría
        verify(auditoriaService, never()).registrarOperacion(
                anyInt(),
                anyString(),
                anyString(),
                anyInt(),
                anyString()
        );
    }

    @Test
    void crearProducto_CaracteristicaNoPermitida_LanzaExcepcion() {

        ProductoRequest request = new ProductoRequest(
                "LAP-006",
                "Lenovo IdeaPad",
                "Laptop para estudiantes",
                1,
                1,
                "IdeaPad 3",
                null,
                null,
                12,
                new BigDecimal("750.00"),
                5,
                true,
                true,
                List.of(
                        new ValorCaracteristicaRequest(99, "Intel Core i7")
                )
        );

        // Simular que el SKU no existe
        when(productoRepository.existsBySku("LAP-006"))
                .thenReturn(false);

        // Crear subcategoría
        Subcategoria subcategoria = new Subcategoria();
        subcategoria.setIdSubcategoria(1);
        subcategoria.setNombre("Laptops");

        // Crear característica permitida
        Caracteristica caracteristica = new Caracteristica();
        caracteristica.setIdCaracteristica(1);
        caracteristica.setNombre("Procesador");

        subcategoria.setCaracteristicas(
                new HashSet<>(List.of(caracteristica))
        );

        // Simular búsqueda de subcategoría y marca
        when(subcategoriaRepository.findById(1))
                .thenReturn(Optional.of(subcategoria));

        when(marcaRepository.findById(1))
                .thenReturn(Optional.of(new Marca()));

        // Comprobar excepción
        assertThrows(ReglaNegocioException.class, () -> {
            productoService.crear(request, 1);
        });

        // Verificar que no guardó
        verify(productoRepository, never()).save(any(Producto.class));

        // Verificar que no registró auditoría
        verify(auditoriaService, never()).registrarOperacion(
                anyInt(),
                anyString(),
                anyString(),
                anyInt(),
                anyString()
        );
    }
    // =====================================================
    // ACTUALIZAR PRODUCTO
    // =====================================================

    @Test
    void actualizarProducto_Valido_RetornaProducto() {

        ProductoRequest request = new ProductoRequest(
                "LAP-001",
                "Lenovo ThinkPad Actualizada",
                "Laptop actualizada para trabajo",
                1,
                1,
                "ThinkPad E14",
                null,
                null,
                24,
                new BigDecimal("950.00"),
                10,
                true,
                true,
                List.of()
        );

        // Crear categoría
        Categoria categoria = new Categoria();
        categoria.setIdCategoria(1);
        categoria.setNombre("Computadoras");

        // Crear subcategoría
        Subcategoria subcategoria = new Subcategoria();
        subcategoria.setIdSubcategoria(1);
        subcategoria.setNombre("Laptops");
        subcategoria.setCategoria(categoria);

        // Crear marca
        Marca marca = new Marca();
        marca.setIdMarca(1);
        marca.setNombre("Lenovo");

        // Crear producto existente
        Producto producto = new Producto();
        producto.setIdProducto(1);
        producto.setSku("LAP-001");
        producto.setNombre("Lenovo ThinkPad");
        producto.setDescripcion("Laptop anterior");
        producto.setSubcategoria(subcategoria);
        producto.setMarca(marca);
        producto.setGarantiaMeses(12);
        producto.setPrecioReferenciaUsd(new BigDecimal("850.00"));
        producto.setStockMinimo(5);
        producto.setControlaSerie(true);
        producto.setActivo(true);

        // Simular búsqueda del producto
        when(productoRepository.buscarDetalle(1))
                .thenReturn(Optional.of(producto));

        // Simular que no existe otro producto con ese SKU
        when(productoRepository.existsBySkuAndIdProductoNot("LAP-001", 1))
                .thenReturn(false);

        // Simular búsqueda de subcategoría y marca
        when(subcategoriaRepository.findById(1))
                .thenReturn(Optional.of(subcategoria));

        when(marcaRepository.findById(1))
                .thenReturn(Optional.of(marca));

        // Ejecutar actualización
        ProductoResponse resultado = productoService.actualizar(1, request, 1);

        // Comprobar resultados
        assertNotNull(resultado);
        assertEquals("Lenovo ThinkPad Actualizada", resultado.nombre());
        assertEquals("LAP-001", resultado.sku());

        // Verificar auditoría
        verify(auditoriaService).registrarOperacion(
                1,
                AuditoriaService.ACTUALIZAR,
                "producto",
                1,
                "Producto actualizado: LAP-001"
        );
    }


    @Test
    void actualizarProducto_SkuDuplicado_LanzaExcepcion() {

        ProductoRequest request = new ProductoRequest(
                "LAP-002",
                "Lenovo ThinkPad",
                "Laptop actualizada",
                1,
                1,
                "ThinkPad E14",
                null,
                null,
                24,
                new BigDecimal("950.00"),
                10,
                true,
                true,
                List.of()
        );

        // Crear producto existente
        Producto producto = new Producto();
        producto.setIdProducto(1);
        producto.setSku("LAP-001");

        // Simular búsqueda
        when(productoRepository.buscarDetalle(1))
                .thenReturn(Optional.of(producto));

        // Simular SKU duplicado
        when(productoRepository.existsBySkuAndIdProductoNot("LAP-002", 1))
                .thenReturn(true);

        // Comprobar excepción
        assertThrows(ReglaNegocioException.class, () -> {
            productoService.actualizar(1, request, 1);
        });

        // Verificar consulta del SKU
        verify(productoRepository)
                .existsBySkuAndIdProductoNot("LAP-002", 1);

        // Verificar que NO registró auditoría
        verify(auditoriaService, never()).registrarOperacion(
                anyInt(),
                anyString(),
                anyString(),
                anyInt(),
                anyString()
        );
    }
    @Test
    void actualizarProducto_NoExiste_LanzaExcepcion() {

        Integer id = 100;

        // Simular que el producto no existe
        when(productoRepository.buscarDetalle(id))
                .thenReturn(Optional.empty());

        // Comprobar que lanza la excepción
        assertThrows(RecursoNoEncontradoException.class, () -> {
            productoService.actualizar(id, null, 1);
        });

        // Verificar que buscó el producto
        verify(productoRepository).buscarDetalle(id);

        // Verificar que NO registró auditoría
        verify(auditoriaService, never()).registrarOperacion(
                anyInt(),
                anyString(),
                anyString(),
                anyInt(),
                anyString()
        );
    }


    @Test
    void actualizarProducto_ActualizaFichaTecnica() {

        // Características existentes
        Caracteristica procesador = new Caracteristica();
        procesador.setIdCaracteristica(1);
        procesador.setNombre("Procesador");

        Caracteristica ram = new Caracteristica();
        ram.setIdCaracteristica(2);
        ram.setNombre("RAM");

        // Nueva característica permitida
        Caracteristica almacenamiento = new Caracteristica();
        almacenamiento.setIdCaracteristica(3);
        almacenamiento.setNombre("Almacenamiento");

        // Subcategoría con las tres características permitidas
        Categoria categoria = new Categoria();
        categoria.setIdCategoria(1);

        Subcategoria subcategoria = new Subcategoria();
        subcategoria.setIdSubcategoria(1);
        subcategoria.setCategoria(categoria);
        subcategoria.setCaracteristicas(
                new HashSet<>(List.of(procesador, ram, almacenamiento))
        );

        Marca marca = new Marca();
        marca.setIdMarca(1);

        // Producto con dos características existentes
        Producto producto = new Producto();
        producto.setIdProducto(1);
        producto.setSku("LAP-001");
        producto.setSubcategoria(subcategoria);
        producto.setMarca(marca);

        producto.agregarCaracteristica(procesador, "Intel i5");
        producto.agregarCaracteristica(ram, "8 GB");

        // Solicitud: actualizar procesador, eliminar RAM y agregar almacenamiento
        ProductoRequest request = new ProductoRequest(
                "LAP-001",
                "Laptop Lenovo",
                "Laptop para oficina",
                1,
                1,
                "ThinkPad",
                null,
                null,
                12,
                new BigDecimal("2500.00"),
                5,
                true,
                true,
                List.of(
                        new ValorCaracteristicaRequest(1, "Intel i7"),
                        new ValorCaracteristicaRequest(3, "512 GB SSD")
                )
        );

        // Simular repositorios
        when(productoRepository.buscarDetalle(1))
                .thenReturn(Optional.of(producto));

        when(productoRepository.existsBySkuAndIdProductoNot("LAP-001", 1))
                .thenReturn(false);

        when(subcategoriaRepository.findById(1))
                .thenReturn(Optional.of(subcategoria));

        when(marcaRepository.findById(1))
                .thenReturn(Optional.of(marca));

        // Ejecutar actualización
        productoService.actualizar(1, request, 1);

        // Verificar resultado
        assertEquals(2, producto.getCaracteristicas().size());

        assertTrue(producto.getCaracteristicas().stream()
                .anyMatch(c -> c.getCaracteristica().getIdCaracteristica() == 1
                        && c.getValor().equals("Intel i7")));

        assertFalse(producto.getCaracteristicas().stream()
                .anyMatch(c -> c.getCaracteristica().getIdCaracteristica() == 2));

        assertTrue(producto.getCaracteristicas().stream()
                .anyMatch(c -> c.getCaracteristica().getIdCaracteristica() == 3
                        && c.getValor().equals("512 GB SSD")));

        verify(auditoriaService).registrarOperacion(
                1,
                AuditoriaService.ACTUALIZAR,
                "producto",
                1,
                "Producto actualizado: LAP-001"
        );
    }


    // =====================================================
    // ELIMINAR PRODUCTO
    // =====================================================

    @Test
    void eliminarProducto_Existe_EliminaCorrectamente() {

        // Crear producto
        Producto producto = new Producto();
        producto.setIdProducto(1);
        producto.setSku("LAP-001");
        producto.setNombre("Lenovo ThinkPad");

        // Simular búsqueda
        when(productoRepository.findById(1))
                .thenReturn(Optional.of(producto));

        // Ejecutar eliminación
        productoService.eliminar(1, 1);

        // Verificar eliminación
        verify(productoRepository).delete(producto);

        // Verificar flush
        verify(productoRepository).flush();

        // Verificar auditoría
        verify(auditoriaService).registrarOperacion(
                1,
                AuditoriaService.ELIMINAR,
                "producto",
                1,
                "Producto eliminado: LAP-001"
        );
    }


    @Test
    void eliminarProducto_NoExiste_LanzaExcepcion() {

        Integer id = 100;

        // Simular que el producto no existe
        when(productoRepository.findById(id))
                .thenReturn(Optional.empty());

        // Comprobar excepción
        assertThrows(RecursoNoEncontradoException.class, () -> {
            productoService.eliminar(id, 1);
        });

        // Verificar búsqueda
        verify(productoRepository).findById(id);

        // Verificar que NO intentó eliminar
        verify(productoRepository, never()).delete(any(Producto.class));

        // Verificar que NO registró auditoría
        verify(auditoriaService, never()).registrarOperacion(
                anyInt(),
                anyString(),
                anyString(),
                anyInt(),
                anyString()
        );
    }


    @Test
    void eliminarProducto_TieneRegistrosRelacionados_LanzaExcepcion() {

        // Crear producto
        Producto producto = new Producto();
        producto.setIdProducto(1);
        producto.setSku("LAP-001");
        producto.setNombre("Lenovo ThinkPad");

        // Simular búsqueda
        when(productoRepository.findById(1))
                .thenReturn(Optional.of(producto));

        // Simular error de clave foránea
        doThrow(new DataIntegrityViolationException("Error de clave foránea"))
                .when(productoRepository).flush();

        // Comprobar excepción
        assertThrows(ReglaNegocioException.class, () -> {
            productoService.eliminar(1, 1);
        });

        // Verificar que intentó eliminar
        verify(productoRepository).delete(producto);

        // Verificar flush
        verify(productoRepository).flush();

        // Verificar que NO registró auditoría
        verify(auditoriaService, never()).registrarOperacion(
                anyInt(),
                anyString(),
                anyString(),
                anyInt(),
                anyString()
        );
    }

}
