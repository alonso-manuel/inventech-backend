package pe.edu.inventech.security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import pe.edu.inventech.model.Usuario;
import pe.edu.inventech.repository.UsuarioRepository;

/**
 * Le indica a Spring Security cómo cargar un usuario desde la tabla usuario.
 * Lo usa el AuthenticationManager en el login para comparar la contraseña con BCrypt.
 */
@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        return User.withUsername(usuario.getEmail())
                .password(usuario.getPasswordHash())
                .roles(usuario.getRol().getNombre())   // se convierte en ROLE_ADMIN, ROLE_GERENTE, ...
                .disabled(!Boolean.TRUE.equals(usuario.getActivo()))
                .build();
    }
}
