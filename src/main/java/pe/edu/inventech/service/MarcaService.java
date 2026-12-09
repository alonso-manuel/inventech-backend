package pe.edu.inventech.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.inventech.dto.MarcaRequest;
import pe.edu.inventech.dto.MarcaResponse;
import pe.edu.inventech.exception.RecursoNoEncontradoException;
import pe.edu.inventech.exception.ReglaNegocioException;
import pe.edu.inventech.mapper.CatalogoMapper;
import pe.edu.inventech.model.Marca;
import pe.edu.inventech.repository.MarcaRepository;
import pe.edu.inventech.repository.ProductoRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class MarcaService {

    private final MarcaRepository marcaRepository;
    private final ProductoRepository productoRepository;
    private final AuditoriaService auditoriaService;

    public MarcaService(MarcaRepository marcaRepository, ProductoRepository productoRepository,
                        AuditoriaService auditoriaService) {
        this.marcaRepository = marcaRepository;
        this.productoRepository = productoRepository;
        this.auditoriaService = auditoriaService;
    }

    public List<MarcaResponse> listar() {
        return marcaRepository.findAllByOrderByNombreAsc().stream().map(CatalogoMapper::toResponse).toList();
    }

    public MarcaResponse obtener(Integer id) {
        return CatalogoMapper.toResponse(buscar(id));
    }

    @Transactional
    public MarcaResponse crear(MarcaRequest request, Integer idUsuario) {
        String nombre = Textos.limpiar(request.nombre());
        if (marcaRepository.existsByNombre(nombre)) {
            throw new ReglaNegocioException("Ya existe una marca con el nombre " + nombre);
        }
        Marca marca = new Marca();
        marca.setNombre(nombre);
        marca.setActivo(request.activo() == null || request.activo());
        marcaRepository.save(marca);
        auditoriaService.registrarOperacion(idUsuario, AuditoriaService.CREAR, "marca",
                marca.getIdMarca(), "Marca creada: " + nombre);
        return CatalogoMapper.toResponse(marca);
    }

    @Transactional
    public MarcaResponse actualizar(Integer id, MarcaRequest request, Integer idUsuario) {
        Marca marca = buscar(id);
        String nombre = Textos.limpiar(request.nombre());
        if (marcaRepository.existsByNombreAndIdMarcaNot(nombre, id)) {
            throw new ReglaNegocioException("Ya existe otra marca con el nombre " + nombre);
        }
        marca.setNombre(nombre);
        if (request.activo() != null) {
            marca.setActivo(request.activo());
        }
        auditoriaService.registrarOperacion(idUsuario, AuditoriaService.ACTUALIZAR, "marca", id,
                "Marca actualizada: " + nombre);
        return CatalogoMapper.toResponse(marca);
    }

    /** Solo se elimina si ningún producto la usa; si no, se debe desactivar. */
    @Transactional
    public void eliminar(Integer id, Integer idUsuario) {
        Marca marca = buscar(id);
        if (productoRepository.existsByMarcaIdMarca(id)) {
            throw new ReglaNegocioException("La marca tiene productos y no se puede eliminar. Puede desactivarla.");
        }
        try {
            marcaRepository.delete(marca);
            marcaRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ReglaNegocioException("La marca está en uso y no se puede eliminar");
        }
        auditoriaService.registrarOperacion(idUsuario, AuditoriaService.ELIMINAR, "marca", id,
                "Marca eliminada: " + marca.getNombre());
    }

    private Marca buscar(Integer id) {
        return marcaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Marca", id));
    }
}
