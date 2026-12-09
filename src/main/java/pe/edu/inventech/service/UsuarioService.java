package pe.edu.inventech.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.inventech.dto.RolResponse;
import pe.edu.inventech.dto.UsuarioRequest;
import pe.edu.inventech.dto.UsuarioResponse;
import pe.edu.inventech.dto.UsuarioUpdateRequest;
import pe.edu.inventech.exception.RecursoNoEncontradoException;
import pe.edu.inventech.exception.ReglaNegocioException;
import pe.edu.inventech.mapper.UsuarioMapper;
import pe.edu.inventech.model.Rol;
import pe.edu.inventech.model.Usuario;
import pe.edu.inventech.repository.RolRepository;
import pe.edu.inventech.repository.UsuarioRepository;

import java.util.List;

/** Gestión de usuarios (solo ADMIN). Las contraseñas se guardan cifradas con BCrypt. */
@Service
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditoriaService auditoriaService;

    public UsuarioService(UsuarioRepository usuarioRepository, RolRepository rolRepository,
                          PasswordEncoder passwordEncoder, AuditoriaService auditoriaService) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditoriaService = auditoriaService;
    }

    public List<UsuarioResponse> listar() {
        return usuarioRepository.listarConRol().stream().map(UsuarioMapper::toResponse).toList();
    }

    public UsuarioResponse obtener(Integer id) {
        return UsuarioMapper.toResponse(buscar(id));
    }

    public List<RolResponse> listarRoles() {
        return rolRepository.findAll().stream().map(UsuarioMapper::toResponse).toList();
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest request, Integer idUsuarioActual) {
        String email = request.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmail(email)) {
            throw new ReglaNegocioException("Ya existe un usuario con el correo " + email);
        }
        Usuario usuario = new Usuario();
        usuario.setNombres(request.nombres().trim());
        usuario.setApellidos(request.apellidos().trim());
        usuario.setEmail(email);
        usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        usuario.setRol(buscarRol(request.idRol()));
        usuario.setActivo(true);
        usuarioRepository.save(usuario);

        auditoriaService.registrarOperacion(idUsuarioActual, AuditoriaService.CREAR, "usuario",
                usuario.getIdUsuario(), "Usuario creado: " + email);
        return UsuarioMapper.toResponse(usuario);
    }

    @Transactional
    public UsuarioResponse actualizar(Integer id, UsuarioUpdateRequest request, Integer idUsuarioActual) {
        Usuario usuario = buscar(id);
        String email = request.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmailAndIdUsuarioNot(email, id)) {
            throw new ReglaNegocioException("Ya existe otro usuario con el correo " + email);
        }
        if (id.equals(idUsuarioActual) && !Boolean.TRUE.equals(request.activo())) {
            throw new ReglaNegocioException("No puede desactivar su propio usuario", HttpStatus.BAD_REQUEST);
        }
        usuario.setNombres(request.nombres().trim());
        usuario.setApellidos(request.apellidos().trim());
        usuario.setEmail(email);
        usuario.setRol(buscarRol(request.idRol()));
        usuario.setActivo(request.activo());

        // La contraseña solo cambia si se envía una nueva
        if (request.password() != null && !request.password().isBlank()) {
            if (request.password().length() < 8 || request.password().length() > 72) {
                throw new ReglaNegocioException("La contraseña debe tener entre 8 y 72 caracteres",
                        HttpStatus.BAD_REQUEST);
            }
            usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        }

        auditoriaService.registrarOperacion(idUsuarioActual, AuditoriaService.ACTUALIZAR, "usuario", id,
                "Usuario actualizado: " + email);
        return UsuarioMapper.toResponse(usuario);
    }

    /** No se borra físicamente (tiene operaciones asociadas): se desactiva. */
    @Transactional
    public void desactivar(Integer id, Integer idUsuarioActual) {
        if (id.equals(idUsuarioActual)) {
            throw new ReglaNegocioException("No puede desactivar su propio usuario", HttpStatus.BAD_REQUEST);
        }
        Usuario usuario = buscar(id);
        usuario.setActivo(false);
        auditoriaService.registrarOperacion(idUsuarioActual, AuditoriaService.ELIMINAR, "usuario", id,
                "Usuario desactivado: " + usuario.getEmail());
    }

    private Usuario buscar(Integer id) {
        return usuarioRepository.buscarConRol(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario", id));
    }

    private Rol buscarRol(Integer idRol) {
        return rolRepository.findById(idRol)
                .orElseThrow(() -> new RecursoNoEncontradoException("Rol", idRol));
    }
}
