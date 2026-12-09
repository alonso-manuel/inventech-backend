package pe.edu.inventech.mapper;

import pe.edu.inventech.dto.RolResponse;
import pe.edu.inventech.dto.UsuarioResponse;
import pe.edu.inventech.model.Rol;
import pe.edu.inventech.model.Usuario;

/** Convierte entidades de seguridad a DTO. Se usa dentro de la transacción del service. */
public final class UsuarioMapper {

    private UsuarioMapper() {
    }

    public static UsuarioResponse toResponse(Usuario u) {
        return new UsuarioResponse(
                u.getIdUsuario(),
                u.getNombres(),
                u.getApellidos(),
                u.getEmail(),
                u.getRol().getIdRol(),
                u.getRol().getNombre(),
                u.getActivo(),
                u.getFechaCreacion(),
                u.getUltimoAcceso());
    }

    public static RolResponse toResponse(Rol r) {
        return new RolResponse(r.getIdRol(), r.getNombre(), r.getDescripcion());
    }
}
