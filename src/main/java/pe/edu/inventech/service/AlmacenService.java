package pe.edu.inventech.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.inventech.dto.AlmacenRequest;
import pe.edu.inventech.dto.AlmacenResponse;
import pe.edu.inventech.exception.RecursoNoEncontradoException;
import pe.edu.inventech.exception.ReglaNegocioException;
import pe.edu.inventech.mapper.AlmacenMapper;
import pe.edu.inventech.model.Almacen;
import pe.edu.inventech.repository.AlmacenRepository;
import pe.edu.inventech.repository.CompraRepository;
import pe.edu.inventech.repository.InventarioRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AlmacenService {

    private final AlmacenRepository almacenRepository;
    private final InventarioRepository inventarioRepository;
    private final CompraRepository compraRepository;
    private final AuditoriaService auditoriaService;

    public AlmacenService(AlmacenRepository almacenRepository, InventarioRepository inventarioRepository,
                          CompraRepository compraRepository, AuditoriaService auditoriaService) {
        this.almacenRepository = almacenRepository;
        this.inventarioRepository = inventarioRepository;
        this.compraRepository = compraRepository;
        this.auditoriaService = auditoriaService;
    }

    public List<AlmacenResponse> listar() {
        return almacenRepository.findAllByOrderByNombreAsc().stream().map(AlmacenMapper::toResponse).toList();
    }

    public AlmacenResponse obtener(Integer id) {
        return AlmacenMapper.toResponse(buscar(id));
    }

    @Transactional
    public AlmacenResponse crear(AlmacenRequest request, Integer idUsuario) {
        String nombre = Textos.limpiar(request.nombre());
        if (almacenRepository.existsByNombre(nombre)) {
            throw new ReglaNegocioException("Ya existe un almacén con el nombre " + nombre);
        }
        Almacen a = new Almacen();
        a.setNombre(nombre);
        a.setDireccion(Textos.opcional(request.direccion()));
        a.setActivo(request.activo() == null || request.activo());
        almacenRepository.save(a);
        auditoriaService.registrarOperacion(idUsuario, AuditoriaService.CREAR, "almacen", a.getIdAlmacen(),
                "Almacén creado: " + nombre);
        return AlmacenMapper.toResponse(a);
    }

    @Transactional
    public AlmacenResponse actualizar(Integer id, AlmacenRequest request, Integer idUsuario) {
        Almacen a = buscar(id);
        String nombre = Textos.limpiar(request.nombre());
        if (almacenRepository.existsByNombreAndIdAlmacenNot(nombre, id)) {
            throw new ReglaNegocioException("Ya existe otro almacén con el nombre " + nombre);
        }
        a.setNombre(nombre);
        a.setDireccion(Textos.opcional(request.direccion()));
        if (request.activo() != null) {
            a.setActivo(request.activo());
        }
        auditoriaService.registrarOperacion(idUsuario, AuditoriaService.ACTUALIZAR, "almacen", id,
                "Almacén actualizado: " + nombre);
        return AlmacenMapper.toResponse(a);
    }

    /** Solo se elimina si nunca tuvo stock ni compras; si no, se debe desactivar. */
    @Transactional
    public void eliminar(Integer id, Integer idUsuario) {
        Almacen a = buscar(id);
        if (inventarioRepository.existsByAlmacenIdAlmacen(id) || compraRepository.existsByAlmacenIdAlmacen(id)) {
            throw new ReglaNegocioException("El almacén tiene stock o compras registradas y no se puede eliminar. "
                    + "Puede desactivarlo.");
        }
        try {
            almacenRepository.delete(a);
            almacenRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ReglaNegocioException("El almacén está en uso y no se puede eliminar");
        }
        auditoriaService.registrarOperacion(idUsuario, AuditoriaService.ELIMINAR, "almacen", id,
                "Almacén eliminado: " + a.getNombre());
    }

    Almacen buscar(Integer id) {
        return almacenRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Almacén", id));
    }
}
