package pe.edu.inventech.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.inventech.dto.SubcategoriaRequest;
import pe.edu.inventech.dto.SubcategoriaResponse;
import pe.edu.inventech.exception.RecursoNoEncontradoException;
import pe.edu.inventech.exception.ReglaNegocioException;
import pe.edu.inventech.mapper.CatalogoMapper;
import pe.edu.inventech.model.Caracteristica;
import pe.edu.inventech.model.Categoria;
import pe.edu.inventech.model.Subcategoria;
import pe.edu.inventech.repository.CaracteristicaRepository;
import pe.edu.inventech.repository.CategoriaRepository;
import pe.edu.inventech.repository.ProductoRepository;
import pe.edu.inventech.repository.SubcategoriaRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class SubcategoriaService {

    private final SubcategoriaRepository subcategoriaRepository;
    private final CategoriaRepository categoriaRepository;
    private final CaracteristicaRepository caracteristicaRepository;
    private final ProductoRepository productoRepository;
    private final AuditoriaService auditoriaService;

    public SubcategoriaService(SubcategoriaRepository subcategoriaRepository,
                               CategoriaRepository categoriaRepository,
                               CaracteristicaRepository caracteristicaRepository,
                               ProductoRepository productoRepository,
                               AuditoriaService auditoriaService) {
        this.subcategoriaRepository = subcategoriaRepository;
        this.categoriaRepository = categoriaRepository;
        this.caracteristicaRepository = caracteristicaRepository;
        this.productoRepository = productoRepository;
        this.auditoriaService = auditoriaService;
    }

    /** Lista todas o solo las de una categoría (idCategoria opcional). */
    public List<SubcategoriaResponse> listar(Integer idCategoria) {
        return subcategoriaRepository.listar(idCategoria).stream().map(CatalogoMapper::toResumen).toList();
    }

    /** Detalle con la plantilla de ficha técnica (la usa el formulario de productos). */
    public SubcategoriaResponse obtener(Integer id) {
        return CatalogoMapper.toDetalle(buscarConPlantilla(id));
    }

    @Transactional
    public SubcategoriaResponse crear(SubcategoriaRequest request, Integer idUsuario) {
        String nombre = Textos.limpiar(request.nombre());
        Categoria categoria = buscarCategoria(request.idCategoria());
        if (subcategoriaRepository.existsByCategoriaIdCategoriaAndNombre(categoria.getIdCategoria(), nombre)) {
            throw new ReglaNegocioException("La categoría ya tiene una subcategoría llamada " + nombre);
        }
        Subcategoria s = new Subcategoria();
        s.setCategoria(categoria);
        s.setNombre(nombre);
        s.setActivo(request.activo() == null || request.activo());
        s.setCaracteristicas(buscarCaracteristicas(request.idsCaracteristicas()));
        subcategoriaRepository.save(s);
        auditoriaService.registrarOperacion(idUsuario, AuditoriaService.CREAR, "subcategoria",
                s.getIdSubcategoria(), "Subcategoría creada: " + nombre);
        return CatalogoMapper.toDetalle(s);
    }

    @Transactional
    public SubcategoriaResponse actualizar(Integer id, SubcategoriaRequest request, Integer idUsuario) {
        Subcategoria s = buscarConPlantilla(id);
        String nombre = Textos.limpiar(request.nombre());
        Categoria categoria = buscarCategoria(request.idCategoria());
        if (subcategoriaRepository.existsByCategoriaIdCategoriaAndNombreAndIdSubcategoriaNot(
                categoria.getIdCategoria(), nombre, id)) {
            throw new ReglaNegocioException("La categoría ya tiene otra subcategoría llamada " + nombre);
        }
        s.setCategoria(categoria);
        s.setNombre(nombre);
        if (request.activo() != null) {
            s.setActivo(request.activo());
        }
        // Se reemplaza la plantilla: quita las que ya no vienen y agrega las nuevas
        Set<Caracteristica> nuevas = buscarCaracteristicas(request.idsCaracteristicas());
        s.getCaracteristicas().retainAll(nuevas);
        s.getCaracteristicas().addAll(nuevas);

        auditoriaService.registrarOperacion(idUsuario, AuditoriaService.ACTUALIZAR, "subcategoria", id,
                "Subcategoría actualizada: " + nombre);
        return CatalogoMapper.toDetalle(s);
    }

    /** Solo se elimina si no tiene productos; su plantilla se borra junto con ella. */
    @Transactional
    public void eliminar(Integer id, Integer idUsuario) {
        Subcategoria s = buscarConPlantilla(id);
        if (productoRepository.existsBySubcategoriaIdSubcategoria(id)) {
            throw new ReglaNegocioException(
                    "La subcategoría tiene productos y no se puede eliminar. Puede desactivarla.");
        }
        try {
            subcategoriaRepository.delete(s);
            subcategoriaRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ReglaNegocioException("La subcategoría está en uso y no se puede eliminar");
        }
        auditoriaService.registrarOperacion(idUsuario, AuditoriaService.ELIMINAR, "subcategoria", id,
                "Subcategoría eliminada: " + s.getNombre());
    }

    private Subcategoria buscarConPlantilla(Integer id) {
        return subcategoriaRepository.buscarConPlantilla(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Subcategoría", id));
    }

    private Categoria buscarCategoria(Integer idCategoria) {
        return categoriaRepository.findById(idCategoria)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría", idCategoria));
    }

    /** Valida que todas las características existan. Una lista null o vacía = sin plantilla. */
    private Set<Caracteristica> buscarCaracteristicas(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return new HashSet<>();
        }
        Set<Integer> unicos = new HashSet<>(ids);
        List<Caracteristica> encontradas = caracteristicaRepository.findAllById(unicos);
        if (encontradas.size() != unicos.size()) {
            throw new ReglaNegocioException("Alguna de las características indicadas no existe",
                    HttpStatus.BAD_REQUEST);
        }
        return new HashSet<>(encontradas);
    }
}
