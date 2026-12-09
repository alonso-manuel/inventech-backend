package pe.edu.inventech.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.inventech.dto.LoginRequest;
import pe.edu.inventech.dto.LoginResponse;
import pe.edu.inventech.dto.UsuarioResponse;
import pe.edu.inventech.exception.RecursoNoEncontradoException;
import pe.edu.inventech.mapper.UsuarioMapper;
import pe.edu.inventech.model.Usuario;
import pe.edu.inventech.repository.UsuarioRepository;
import pe.edu.inventech.security.JwtService;

import java.time.LocalDateTime;

/**
 * Lógica del inicio de sesión:
 * 1. El AuthenticationManager busca el usuario y compara la contraseña con BCrypt.
 * 2. Si falla: se audita LOGIN_FALLIDO y se responde 401 con un mensaje genérico.
 * 3. Si es correcto: se actualiza ultimo_acceso, se audita LOGIN_EXITOSO y se genera el token JWT.
 */
@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;
    private final AuditoriaService auditoriaService;

    public AuthService(AuthenticationManager authenticationManager, UsuarioRepository usuarioRepository,
                       JwtService jwtService, AuditoriaService auditoriaService) {
        this.authenticationManager = authenticationManager;
        this.usuarioRepository = usuarioRepository;
        this.jwtService = jwtService;
        this.auditoriaService = auditoriaService;
    }

    @Transactional
    public LoginResponse login(LoginRequest request, String ip) {
        String email = request.email().trim().toLowerCase();
        try {
            authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(email, request.password()));
        } catch (AuthenticationException ex) {
            auditoriaService.registrar(null, email, AuditoriaService.LOGIN_FALLIDO, "usuario", null,
                    "Intento de inicio de sesión fallido", ip);
            // Mensaje genérico: no se revela si el correo existe o si la contraseña es incorrecta
            throw new BadCredentialsException("Credenciales inválidas");
        }

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("Credenciales inválidas"));
        usuario.setUltimoAcceso(LocalDateTime.now());

        auditoriaService.registrar(usuario.getIdUsuario(), null, AuditoriaService.LOGIN_EXITOSO,
                "usuario", usuario.getIdUsuario(), "Inicio de sesión", ip);

        JwtService.TokenGenerado token = jwtService.generarToken(usuario);
        return new LoginResponse(token.token(), "Bearer", token.expiraEn(), UsuarioMapper.toResponse(usuario));
    }

    /** Datos del usuario del token (GET /api/auth/perfil). */
    @Transactional(readOnly = true)
    public UsuarioResponse perfil(Integer idUsuario) {
        return usuarioRepository.buscarConRol(idUsuario)
                .map(UsuarioMapper::toResponse)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario", idUsuario));
    }
}
