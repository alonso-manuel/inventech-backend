package pe.edu.inventech.dto;

public record ProveedorResponse(
        Integer idProveedor,
        String ruc,
        String razonSocial,
        String nombreComercial,
        String telefono,
        String email,
        String direccion,
        Boolean activo) {
}
