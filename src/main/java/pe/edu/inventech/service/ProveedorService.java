package pe.edu.inventech.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.inventech.dto.ProveedorRequest;
import pe.edu.inventech.dto.ProveedorResponse;
import pe.edu.inventech.dto.TipoComprobanteResponse;
import pe.edu.inventech.exception.RecursoNoEncontradoException;
import pe.edu.inventech.exception.ReglaNegocioException;
import pe.edu.inventech.mapper.AlmacenMapper;
import pe.edu.inventech.model.Proveedor;
import pe.edu.inventech.repository.CompraRepository;
import pe.edu.inventech.repository.ProveedorRepository;
import pe.edu.inventech.repository.TipoComprobanteRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProveedorService {

    private final ProveedorRepository proveedorRepository;
    private final CompraRepository compraRepository;
    private final TipoComprobanteRepository tipoComprobanteRepository;
    private final AuditoriaService auditoriaService;

    public ProveedorService(ProveedorRepository proveedorRepository, CompraRepository compraRepository,
                            TipoComprobanteRepository tipoComprobanteRepository,
                            AuditoriaService auditoriaService) {
        this.proveedorRepository = proveedorRepository;
        this.compraRepository = compraRepository;
        this.tipoComprobanteRepository = tipoComprobanteRepository;
        this.auditoriaService = auditoriaService;
    }

    public List<ProveedorResponse> listar(String texto) {
        String patron = (texto == null || texto.isBlank()) ? null : "%" + texto.trim().toLowerCase() + "%";
        return proveedorRepository.listar(patron).stream().map(AlmacenMapper::toResponse).toList();
    }

    public ProveedorResponse obtener(Integer id) {
        return AlmacenMapper.toResponse(buscar(id));
    }

    public List<TipoComprobanteResponse> listarTiposComprobante() {
        return tipoComprobanteRepository.findAllByOrderByIdTipoComprobanteAsc().stream()
                .map(AlmacenMapper::toResponse).toList();
    }

    @Transactional
    public ProveedorResponse crear(ProveedorRequest request, Integer idUsuario) {
        String ruc = request.ruc().trim();
        if (proveedorRepository.existsByRuc(ruc)) {
            throw new ReglaNegocioException("Ya existe un proveedor con el RUC " + ruc);
        }
        Proveedor p = new Proveedor();
        p.setRuc(ruc);
        copiar(request, p);
        p.setActivo(request.activo() == null || request.activo());
        proveedorRepository.save(p);
        auditoriaService.registrarOperacion(idUsuario, AuditoriaService.CREAR, "proveedor", p.getIdProveedor(),
                "Proveedor creado: " + ruc);
        return AlmacenMapper.toResponse(p);
    }

    @Transactional
    public ProveedorResponse actualizar(Integer id, ProveedorRequest request, Integer idUsuario) {
        Proveedor p = buscar(id);
        String ruc = request.ruc().trim();
        if (proveedorRepository.existsByRucAndIdProveedorNot(ruc, id)) {
            throw new ReglaNegocioException("Ya existe otro proveedor con el RUC " + ruc);
        }
        p.setRuc(ruc);
        copiar(request, p);
        if (request.activo() != null) {
            p.setActivo(request.activo());
        }
        auditoriaService.registrarOperacion(idUsuario, AuditoriaService.ACTUALIZAR, "proveedor", id,
                "Proveedor actualizado: " + ruc);
        return AlmacenMapper.toResponse(p);
    }

    /** Solo se elimina si no tiene compras; si las tiene, se debe desactivar. */
    @Transactional
    public void eliminar(Integer id, Integer idUsuario) {
        Proveedor p = buscar(id);
        if (compraRepository.existsByProveedorIdProveedor(id)) {
            throw new ReglaNegocioException("El proveedor tiene compras registradas y no se puede eliminar. "
                    + "Puede desactivarlo.");
        }
        try {
            proveedorRepository.delete(p);
            proveedorRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ReglaNegocioException("El proveedor está en uso y no se puede eliminar");
        }
        auditoriaService.registrarOperacion(idUsuario, AuditoriaService.ELIMINAR, "proveedor", id,
                "Proveedor eliminado: " + p.getRuc());
    }

    private void copiar(ProveedorRequest r, Proveedor p) {
        p.setRazonSocial(Textos.limpiar(r.razonSocial()));
        p.setNombreComercial(Textos.opcional(r.nombreComercial()));
        p.setTelefono(Textos.opcional(r.telefono()));
        p.setEmail(Textos.opcional(r.email()));
        p.setDireccion(Textos.opcional(r.direccion()));
    }

    private Proveedor buscar(Integer id) {
        return proveedorRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Proveedor", id));
    }
}
