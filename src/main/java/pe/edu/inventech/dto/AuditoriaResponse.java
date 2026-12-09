package pe.edu.inventech.dto;

import java.time.LocalDateTime;

public record AuditoriaResponse(
        Long idAuditoria,
        String usuario,
        String emailIntento,
        String accion,
        String entidad,
        Integer idEntidad,
        String detalle,
        String ip,
        LocalDateTime fecha) {
}
