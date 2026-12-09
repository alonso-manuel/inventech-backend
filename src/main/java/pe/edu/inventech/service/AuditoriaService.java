package pe.edu.inventech.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.inventech.dto.AuditoriaResponse;
import pe.edu.inventech.dto.PaginaResponse;
import pe.edu.inventech.mapper.AuditoriaMapper;
import pe.edu.inventech.model.Auditoria;
import pe.edu.inventech.repository.AuditoriaRepository;
import pe.edu.inventech.repository.UsuarioRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Registra y consulta la auditoría del sistema. */
@Service
public class AuditoriaService {

    public static final String LOGIN_EXITOSO = "LOGIN_EXITOSO";
    public static final String LOGIN_FALLIDO = "LOGIN_FALLIDO";
    public static final String CREAR = "CREAR";
    public static final String ACTUALIZAR = "ACTUALIZAR";
    public static final String ELIMINAR = "ELIMINAR";
    public static final String ANULAR = "ANULAR";

    private final AuditoriaRepository auditoriaRepository;
    private final UsuarioRepository usuarioRepository;

    public AuditoriaService(AuditoriaRepository auditoriaRepository, UsuarioRepository usuarioRepository) {
        this.auditoriaRepository = auditoriaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Guarda un registro de auditoría en su propia transacción (REQUIRES_NEW):
     * así el registro queda guardado aunque la operación principal falle (por ejemplo un login fallido).
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrar(Integer idUsuario, String emailIntento, String accion,
                          String entidad, Integer idEntidad, String detalle, String ip) {
        Auditoria a = new Auditoria();
        if (idUsuario != null) {
            a.setUsuario(usuarioRepository.getReferenceById(idUsuario));
        }
        a.setEmailIntento(emailIntento);
        a.setAccion(accion);
        a.setEntidad(entidad);
        a.setIdEntidad(idEntidad);
        a.setDetalle(detalle != null && detalle.length() > 500 ? detalle.substring(0, 500) : detalle);
        a.setIp(ip);
        auditoriaRepository.save(a);
    }

    /** Atajo para operaciones de escritura hechas por un usuario autenticado. */
    public void registrarOperacion(Integer idUsuario, String accion, String entidad, Integer idEntidad, String detalle) {
        registrar(idUsuario, null, accion, entidad, idEntidad, detalle, null);
    }

    /** Lista paginada, del registro más reciente al más antiguo. "hasta" incluye todo ese día. */
    @Transactional(readOnly = true)
    public PaginaResponse<AuditoriaResponse> buscar(String accion, LocalDate desde, LocalDate hasta,
                                                    int pagina, int tamanio) {
        LocalDateTime inicio = desde != null ? desde.atStartOfDay() : null;
        LocalDateTime fin = hasta != null ? hasta.plusDays(1).atStartOfDay() : null;
        String filtroAccion = (accion == null || accion.isBlank()) ? null : accion.trim().toUpperCase();
        var page = auditoriaRepository.buscar(filtroAccion, inicio, fin,
                        PageRequest.of(pagina, tamanio, Sort.by(Sort.Direction.DESC, "fecha")))
                .map(AuditoriaMapper::toResponse);
        return PaginaResponse.de(page);
    }
}
