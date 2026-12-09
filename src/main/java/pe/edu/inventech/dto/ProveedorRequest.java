package pe.edu.inventech.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProveedorRequest(
        @NotBlank(message = "El RUC es obligatorio")
        @Pattern(regexp = "(10|15|17|20)\\d{9}", message = "El RUC debe tener 11 dígitos y empezar con 10, 15, 17 o 20")
        String ruc,

        @NotBlank(message = "La razón social es obligatoria")
        @Size(max = 150, message = "Máximo 150 caracteres")
        String razonSocial,

        @Size(max = 100, message = "Máximo 100 caracteres")
        String nombreComercial,

        @Size(max = 20, message = "Máximo 20 caracteres")
        String telefono,

        @Email(message = "El correo no tiene un formato válido")
        @Size(max = 150, message = "Máximo 150 caracteres")
        String email,

        @Size(max = 200, message = "Máximo 200 caracteres")
        String direccion,

        Boolean activo) {
}
