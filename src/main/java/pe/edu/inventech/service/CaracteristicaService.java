package pe.edu.inventech.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.inventech.dto.CaracteristicaRequest;
import pe.edu.inventech.dto.CaracteristicaResponse;
import pe.edu.inventech.exception.RecursoNoEncontradoException;
import pe.edu.inventech.exception.ReglaNegocioException;
import pe.edu.inventech.mapper.CatalogoMapper;
import pe.edu.inventech.model.Caracteristica;
import pe.edu.inventech.repository.CaracteristicaRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CaracteristicaService {

    private final CaracteristicaRepository caracteristicaRepository;
    private final AuditoriaService auditoriaService;

    public CaracteristicaService(CaracteristicaRepository caracteristicaRepository,
                                 AuditoriaService auditoriaService) {
        this.caracteristicaRepository = caracteristicaRepository;
        this.auditoriaService = auditoriaService;
    }

    public List<CaracteristicaResponse> listar() {
        return caracteristicaRepository.findAllByOrderByNombreAsc().stream()
                .map(CatalogoMapper::toResponse).toList();
    }

    public CaracteristicaResponse obtener(Integer id) {
        return CatalogoMapper.toResponse(buscar(id));
    }

    @Transactional
    public CaracteristicaResponse crear(CaracteristicaRequest request, Integer idUsuario) {
        String nombre = Textos.limpiar(request.nombre());
        if (caracteristicaRepository.existsByNombre(nombre)) {
            throw new ReglaNegocioException("Ya existe una característica con el nombre " + nombre);
        }
        Caracteristica c = new Caracteristica();
        c.setNombre(nombre);
        c.setEsFiltro(Boolean.TRUE.equals(request.esFiltro()));
        caracteristicaRepository.save(c);
        auditoriaService.registrarOperacion(idUsuario, AuditoriaService.CREAR, "caracteristica",
                c.getIdCaracteristica(), "Característica creada: " + nombre);
        return CatalogoMapper.toResponse(c);
    }

    @Transactional
    public CaracteristicaResponse actualizar(Integer id, CaracteristicaRequest request, Integer idUsuario) {
        Caracteristica c = buscar(id);
        String nombre = Textos.limpiar(request.nombre());
        if (caracteristicaRepository.existsByNombreAndIdCaracteristicaNot(nombre, id)) {
            throw new ReglaNegocioException("Ya existe otra característica con el nombre " + nombre);
        }
        c.setNombre(nombre);
        if (request.esFiltro() != null) {
            c.setEsFiltro(request.esFiltro());
        }
        auditoriaService.registrarOperacion(idUsuario, AuditoriaService.ACTUALIZAR, "caracteristica", id,
                "Característica actualizada: " + nombre);
        return CatalogoMapper.toResponse(c);
    }

    /** No se elimina si está en la plantilla de una subcategoría o en la ficha de un producto. */
    @Transactional
    public void eliminar(Integer id, Integer idUsuario) {
        Caracteristica c = buscar(id);
        if (caracteristicaRepository.usadaEnPlantilla(id)) {
            throw new ReglaNegocioException(
                    "La característica está en la plantilla de una subcategoría y no se puede eliminar");
        }
        if (caracteristicaRepository.usadaEnProducto(id)) {
            throw new ReglaNegocioException(
                    "La característica tiene valores en la ficha de productos y no se puede eliminar");
        }
        try {
            caracteristicaRepository.delete(c);
            caracteristicaRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ReglaNegocioException("La característica está en uso y no se puede eliminar");
        }
        auditoriaService.registrarOperacion(idUsuario, AuditoriaService.ELIMINAR, "caracteristica", id,
                "Característica eliminada: " + c.getNombre());
    }

    private Caracteristica buscar(Integer id) {
        return caracteristicaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Característica", id));
    }
}
