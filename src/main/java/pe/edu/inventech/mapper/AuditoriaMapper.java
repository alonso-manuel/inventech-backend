package pe.edu.inventech.mapper;

import pe.edu.inventech.dto.AuditoriaResponse;
import pe.edu.inventech.model.Auditoria;

public final class AuditoriaMapper {

    private AuditoriaMapper() {
    }

    public static AuditoriaResponse toResponse(Auditoria a) {
        return new AuditoriaResponse(
                a.getIdAuditoria(),
                a.getUsuario() != null ? a.getUsuario().getEmail() : null,
                a.getEmailIntento(),
                a.getAccion(),
                a.getEntidad(),
                a.getIdEntidad(),
                a.getDetalle(),
                a.getIp(),
                a.getFecha());
    }
}
