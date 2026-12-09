package pe.edu.inventech.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.inventech.dto.PaginaResponse;
import pe.edu.inventech.dto.ProductoRequest;
import pe.edu.inventech.dto.ProductoResponse;
import pe.edu.inventech.dto.ProductoResumenResponse;
import pe.edu.inventech.dto.ValorCaracteristicaRequest;
import pe.edu.inventech.exception.RecursoNoEncontradoException;
import pe.edu.inventech.exception.ReglaNegocioException;
import pe.edu.inventech.mapper.ProductoMapper;
import pe.edu.inventech.model.Caracteristica;
import pe.edu.inventech.model.Marca;
import pe.edu.inventech.model.Producto;
import pe.edu.inventech.model.ProductoCaracteristica;
import pe.edu.inventech.model.Subcategoria;
import pe.edu.inventech.repository.MarcaRepository;
import pe.edu.inventech.repository.ProductoRepository;
import pe.edu.inventech.repository.SubcategoriaRepository;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final SubcategoriaRepository subcategoriaRepository;
    private final MarcaRepository marcaRepository;
    private final AuditoriaService auditoriaService;

    public ProductoService(ProductoRepository productoRepository,
                           SubcategoriaRepository subcategoriaRepository,
                           MarcaRepository marcaRepository,
                           AuditoriaService auditoriaService) {
        this.productoRepository = productoRepository;
        this.subcategoriaRepository = subcategoriaRepository;
        this.marcaRepository = marcaRepository;
        this.auditoriaService = auditoriaService;
    }

    /** Listado paginado y ordenado por nombre. Todos los filtros son opcionales. */
    public PaginaResponse<ProductoResumenResponse> buscar(String texto, Integer idCategoria,
                                                          Integer idSubcategoria, Integer idMarca,
                                                          Boolean activo, int pagina, int tamanio) {
        String patron = (texto == null || texto.isBlank()) ? null : "%" + texto.trim().toLowerCase() + "%";
        var page = productoRepository.buscar(patron, idCategoria, idSubcategoria, idMarca, activo,
                        PageRequest.of(pagina, tamanio, Sort.by("nombre")))
                .map(ProductoMapper::toResumen);
        return PaginaResponse.de(page);
    }

    public ProductoResponse obtener(Integer id) {
        return ProductoMapper.toResponse(buscarDetalle(id));
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest request, Integer idUsuario) {
        String sku = Textos.limpiar(request.sku()).toUpperCase();
        if (productoRepository.existsBySku(sku)) {
            throw new ReglaNegocioException("Ya existe un producto con el SKU " + sku);
        }
        Producto p = new Producto();
        p.setSku(sku);
        copiarDatos(request, p);
        if (request.activo() != null) {
            p.setActivo(request.activo());
        }
        Map<Integer, Caracteristica> plantilla = plantillaDe(p.getSubcategoria());
        for (ValorCaracteristicaRequest v : validarFicha(request.caracteristicas(), plantilla)) {
            p.agregarCaracteristica(plantilla.get(v.idCaracteristica()), Textos.limpiar(v.valor()));
        }
        productoRepository.save(p);
        auditoriaService.registrarOperacion(idUsuario, AuditoriaService.CREAR, "producto",
                p.getIdProducto(), "Producto creado: " + sku);
        return ProductoMapper.toResponse(p);
    }

    @Transactional
    public ProductoResponse actualizar(Integer id, ProductoRequest request, Integer idUsuario) {
        Producto p = buscarDetalle(id);
        String sku = Textos.limpiar(request.sku()).toUpperCase();
        if (productoRepository.existsBySkuAndIdProductoNot(sku, id)) {
            throw new ReglaNegocioException("Ya existe otro producto con el SKU " + sku);
        }
        p.setSku(sku);
        copiarDatos(request, p);
        if (request.activo() != null) {
            p.setActivo(request.activo());
        }
        actualizarFicha(p, request.caracteristicas());
        auditoriaService.registrarOperacion(idUsuario, AuditoriaService.ACTUALIZAR, "producto", id,
                "Producto actualizado: " + sku);
        return ProductoMapper.toResponse(p);
    }

    /**
     * Elimina el producto y su ficha técnica. Si ya tiene stock, compras o movimientos
     * la BD lo impide (llave foránea) y se responde 409: en ese caso se debe desactivar.
     */
    @Transactional
    public void eliminar(Integer id, Integer idUsuario) {
        Producto p = productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto", id));
        try {
            productoRepository.delete(p);
            productoRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ReglaNegocioException(
                    "El producto tiene stock o movimientos registrados y no se puede eliminar. Puede desactivarlo.");
        }
        auditoriaService.registrarOperacion(idUsuario, AuditoriaService.ELIMINAR, "producto", id,
                "Producto eliminado: " + p.getSku());
    }

    // ----------------------------------------------------------------- privados

    private Producto buscarDetalle(Integer id) {
        return productoRepository.buscarDetalle(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto", id));
    }

    /** Copia los campos comunes de crear y actualizar. */
    private void copiarDatos(ProductoRequest r, Producto p) {
        Subcategoria subcategoria = subcategoriaRepository.findById(r.idSubcategoria())
                .orElseThrow(() -> new RecursoNoEncontradoException("Subcategoría", r.idSubcategoria()));
        Marca marca = marcaRepository.findById(r.idMarca())
                .orElseThrow(() -> new RecursoNoEncontradoException("Marca", r.idMarca()));
        p.setNombre(Textos.limpiar(r.nombre()));
        p.setDescripcion(Textos.opcional(r.descripcion()));
        p.setSubcategoria(subcategoria);
        p.setMarca(marca);
        p.setModelo(Textos.opcional(r.modelo()));
        p.setNumeroParte(Textos.opcional(r.numeroParte()));
        p.setUpc(Textos.opcional(r.upc()));
        p.setGarantiaMeses(r.garantiaMeses());
        p.setPrecioReferenciaUsd(r.precioReferenciaUsd());
        p.setStockMinimo(r.stockMinimo());
        if (r.controlaSerie() != null) {
            p.setControlaSerie(r.controlaSerie());
        }
    }

    /** Características permitidas para la subcategoría (su plantilla), indexadas por id. */
    private Map<Integer, Caracteristica> plantillaDe(Subcategoria subcategoria) {
        return subcategoria.getCaracteristicas().stream()
                .collect(Collectors.toMap(Caracteristica::getIdCaracteristica, Function.identity()));
    }

    /** La ficha no puede repetir características ni usar una que no esté en la plantilla. */
    private List<ValorCaracteristicaRequest> validarFicha(List<ValorCaracteristicaRequest> ficha,
                                                         Map<Integer, Caracteristica> plantilla) {
        if (ficha == null) {
            return List.of();
        }
        Set<Integer> vistas = new HashSet<>();
        for (ValorCaracteristicaRequest v : ficha) {
            if (!vistas.add(v.idCaracteristica())) {
                throw new ReglaNegocioException("La característica " + v.idCaracteristica()
                        + " está repetida en la ficha técnica", HttpStatus.BAD_REQUEST);
            }
            if (!plantilla.containsKey(v.idCaracteristica())) {
                throw new ReglaNegocioException("La característica " + v.idCaracteristica()
                        + " no pertenece a la plantilla de la subcategoría", HttpStatus.BAD_REQUEST);
            }
        }
        return ficha;
    }

    /**
     * Sincroniza la ficha técnica: actualiza los valores existentes, quita los que ya no vienen
     * y agrega los nuevos. Se hace así (y no borrando todo) para no chocar con la restricción
     * UNIQUE (id_producto, id_caracteristica) de la tabla.
     */
    private void actualizarFicha(Producto p, List<ValorCaracteristicaRequest> ficha) {
        Map<Integer, Caracteristica> plantilla = plantillaDe(p.getSubcategoria());
        Map<Integer, String> nuevos = new LinkedHashMap<>();
        for (ValorCaracteristicaRequest v : validarFicha(ficha, plantilla)) {
            nuevos.put(v.idCaracteristica(), Textos.limpiar(v.valor()));
        }

        Iterator<ProductoCaracteristica> it = p.getCaracteristicas().iterator();
        while (it.hasNext()) {
            ProductoCaracteristica actual = it.next();
            Integer idCar = actual.getCaracteristica().getIdCaracteristica();
            if (nuevos.containsKey(idCar)) {
                actual.setValor(nuevos.remove(idCar));   // ya existía: se actualiza el valor
            } else {
                it.remove();                             // ya no viene: orphanRemoval lo borra
            }
        }
        nuevos.forEach((idCar, valor) -> p.agregarCaracteristica(plantilla.get(idCar), valor));
    }
}
