package pe.edu.inventech.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Un valor de la ficha técnica: característica + valor (ej. 4 = "Intel Core i7-13700H"). */
public record ValorCaracteristicaRequest(
        @NotNull(message = "La característica es obligatoria")
        Integer idCaracteristica,

        @NotBlank(message = "El valor es obligatorio")
        @Size(max = 150, message = "Máximo 150 caracteres")
        String valor) {
}
