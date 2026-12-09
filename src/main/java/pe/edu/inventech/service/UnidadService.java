package pe.edu.inventech.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.inventech.dto.LineaMovimientoRequest;
import pe.edu.inventech.exception.RecursoNoEncontradoException;
import pe.edu.inventech.exception.ReglaNegocioException;
import pe.edu.inventech.model.*;
import pe.edu.inventech.repository.AlmacenRepository;
import pe.edu.inventech.repository.ProductoRepository;
import pe.edu.inventech.repository.UnidadSerieRepository;

import java.util.*;

/**
 * Validaciones comunes de salidas, traslados y ajustes: busca productos y almacenes,
 * evita líneas repetidas y selecciona las unidades con serie que se van a mover.
 * Se usa siempre dentro de la transacción de la operación.
 */
@Service
@Transactional(propagation = Propagation.MANDATORY)
public class UnidadService {

    private final ProductoRepository productoRepository;
    private final AlmacenRepository almacenRepository;
    private final UnidadSerieRepository unidadSerieRepository;

    public UnidadService(ProductoRepository productoRepository, AlmacenRepository almacenRepository,
                         UnidadSerieRepository unidadSerieRepository) {
        this.productoRepository = productoRepository;
        this.almacenRepository = almacenRepository;
        this.unidadSerieRepository = unidadSerieRepository;
    }

    public Producto producto(Integer id) {
        return productoRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Producto", id));
    }

    /** Almacén existente y activo. */
    public Almacen almacenActivo(Integer id) {
        Almacen a = almacenRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Almacén", id));
        if (!a.getActivo()) {
            throw new ReglaNegocioException("El almacén " + a.getNombre() + " está inactivo", HttpStatus.BAD_REQUEST);
        }
        return a;
    }

    /** Un producto solo puede aparecer en una línea. */
    public void validarSinRepetidos(List<LineaMovimientoRequest> lineas) {
        Set<Integer> vistos = new HashSet<>();
        for (LineaMovimientoRequest l : lineas) {
            if (!vistos.add(l.idProducto())) {
                throw new ReglaNegocioException("El producto " + l.idProducto()
                        + " está repetido: use una sola línea", HttpStatus.BAD_REQUEST);
            }
        }
    }

    /**
     * Producto con serie: valida que lleguen exactamente "cantidad" unidades distintas, del producto,
     * ubicadas en el almacén y DISPONIBLES. Producto sin serie: no debe traer unidades (lista vacía).
     */
    public List<UnidadSerie> seleccionar(Producto producto, Almacen almacen, int cantidad, List<Integer> idsUnidades) {
        List<Integer> ids = idsUnidades == null ? List.of() : idsUnidades;
        if (!Boolean.TRUE.equals(producto.getControlaSerie())) {
            if (!ids.isEmpty()) {
                throw new ReglaNegocioException("El producto " + producto.getSku()
                        + " no controla número de serie: no envíe unidades", HttpStatus.BAD_REQUEST);
            }
            return List.of();
        }
        if (ids.size() != cantidad || new HashSet<>(ids).size() != ids.size()) {
            throw new ReglaNegocioException("El producto " + producto.getSku() + " requiere " + cantidad
                    + " unidades distintas y se enviaron " + ids.size(), HttpStatus.BAD_REQUEST);
        }
        List<UnidadSerie> unidades = unidadSerieRepository.findAllById(ids);
        if (unidades.size() != ids.size()) {
            throw new RecursoNoEncontradoException("Alguna de las unidades indicadas no existe");
        }
        for (UnidadSerie u : unidades) {
            if (!u.getProducto().getIdProducto().equals(producto.getIdProducto())) {
                throw new ReglaNegocioException("La unidad " + u.getNumeroSerie() + " no pertenece al producto "
                        + producto.getSku(), HttpStatus.BAD_REQUEST);
            }
            if (!u.getAlmacen().getIdAlmacen().equals(almacen.getIdAlmacen())) {
                throw new ReglaNegocioException("La unidad " + u.getNumeroSerie() + " no está en " + almacen.getNombre());
            }
            if (u.getEstado() != EstadoUnidad.DISPONIBLE) {
                throw new ReglaNegocioException("La unidad " + u.getNumeroSerie() + " no está disponible (estado "
                        + u.getEstado() + ")");
            }
        }
        return unidades;
    }

    /** Crea unidades nuevas sin compra de origen (ajuste positivo). */
    public List<UnidadSerie> crearPorAjuste(Producto producto, Almacen almacen, int cantidad, List<String> series) {
        List<String> recibidas = series == null ? List.of()
                : series.stream().map(s -> s.trim().toUpperCase()).toList();
        if (!Boolean.TRUE.equals(producto.getControlaSerie())) {
            if (!recibidas.isEmpty()) {
                throw new ReglaNegocioException("El producto " + producto.getSku()
                        + " no controla número de serie: no envíe series", HttpStatus.BAD_REQUEST);
            }
            return List.of();
        }
        if (recibidas.size() != cantidad || new HashSet<>(recibidas).size() != recibidas.size()) {
            throw new ReglaNegocioException("El producto " + producto.getSku() + " requiere " + cantidad
                    + " números de serie distintos", HttpStatus.BAD_REQUEST);
        }
        List<String> existentes = unidadSerieRepository.seriesExistentes(producto.getIdProducto(), recibidas);
        if (!existentes.isEmpty()) {
            throw new ReglaNegocioException("Las series " + existentes + " ya están registradas");
        }
        List<UnidadSerie> nuevas = new ArrayList<>();
        for (String serie : recibidas) {
            UnidadSerie u = new UnidadSerie();
            u.setProducto(producto);
            u.setNumeroSerie(serie);
            u.setAlmacen(almacen);
            nuevas.add(unidadSerieRepository.save(u));
        }
        return nuevas;
    }
}
