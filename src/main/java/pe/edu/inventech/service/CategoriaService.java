package pe.edu.inventech.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.inventech.dto.CategoriaRequest;
import pe.edu.inventech.dto.CategoriaResponse;
import pe.edu.inventech.exception.RecursoNoEncontradoException;
import pe.edu.inventech.exception.ReglaNegocioException;
import pe.edu.inventech.mapper.CatalogoMapper;
import pe.edu.inventech.model.Categoria;
import pe.edu.inventech.repository.CategoriaRepository;
import pe.edu.inventech.repository.SubcategoriaRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final SubcategoriaRepository subcategoriaRepository;
    private final AuditoriaService auditoriaService;

    public CategoriaService(CategoriaRepository categoriaRepository,
                            SubcategoriaRepository subcategoriaRepository,
                            AuditoriaService auditoriaService) {
        this.categoriaRepository = categoriaRepository;
        this.subcategoriaRepository = subcategoriaRepository;
        this.auditoriaService = auditoriaService;
    }

    public List<CategoriaResponse> listar() {
        return categoriaRepository.findAllByOrderByNombreAsc().stream().map(CatalogoMapper::toResponse).toList();
    }

    public CategoriaResponse obtener(Integer id) {
        return CatalogoMapper.toResponse(buscar(id));
    }

    @Transactional
    public CategoriaResponse crear(CategoriaRequest request, Integer idUsuario) {
        String nombre = Textos.limpiar(request.nombre());
        if (categoriaRepository.existsByNombre(nombre)) {
            throw new ReglaNegocioException("Ya existe una categoría con el nombre " + nombre);
        }
        Categoria categoria = new Categoria();
        categoria.setNombre(nombre);
        categoria.setActivo(request.activo() == null || request.activo());
        categoriaRepository.save(categoria);
        auditoriaService.registrarOperacion(idUsuario, AuditoriaService.CREAR, "categoria",
                categoria.getIdCategoria(), "Categoría creada: " + nombre);
        return CatalogoMapper.toResponse(categoria);
    }

    @Transactional
    public CategoriaResponse actualizar(Integer id, CategoriaRequest request, Integer idUsuario) {
        Categoria categoria = buscar(id);
        String nombre = Textos.limpiar(request.nombre());
        if (categoriaRepository.existsByNombreAndIdCategoriaNot(nombre, id)) {
            throw new ReglaNegocioException("Ya existe otra categoría con el nombre " + nombre);
        }
        categoria.setNombre(nombre);
        if (request.activo() != null) {
            categoria.setActivo(request.activo());
        }
        auditoriaService.registrarOperacion(idUsuario, AuditoriaService.ACTUALIZAR, "categoria", id,
                "Categoría actualizada: " + nombre);
        return CatalogoMapper.toResponse(categoria);
    }

    /** Solo se elimina si no tiene subcategorías; si las tiene, se debe desactivar. */
    @Transactional
    public void eliminar(Integer id, Integer idUsuario) {
        Categoria categoria = buscar(id);
        if (subcategoriaRepository.existsByCategoriaIdCategoria(id)) {
            throw new ReglaNegocioException(
                    "La categoría tiene subcategorías y no se puede eliminar. Puede desactivarla.");
        }
        try {
            categoriaRepository.delete(categoria);
            categoriaRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ReglaNegocioException("La categoría está en uso y no se puede eliminar");
        }
        auditoriaService.registrarOperacion(idUsuario, AuditoriaService.ELIMINAR, "categoria", id,
                "Categoría eliminada: " + categoria.getNombre());
    }

    private Categoria buscar(Integer id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría", id));
    }
}
