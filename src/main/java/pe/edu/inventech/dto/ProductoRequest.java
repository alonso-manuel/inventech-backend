package pe.edu.inventech.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

/** Datos para crear o actualizar un producto con su ficha técnica. */
public record ProductoRequest(
        @NotBlank(message = "El SKU es obligatorio")
        @Size(max = 20, message = "Máximo 20 caracteres")
        String sku,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 200, message = "Máximo 200 caracteres")
        String nombre,

        String descripcion,

        @NotNull(message = "La subcategoría es obligatoria")
        Integer idSubcategoria,

        @NotNull(message = "La marca es obligatoria")
        Integer idMarca,

        @Size(max = 80, message = "Máximo 80 caracteres")
        String modelo,

        @Size(max = 50, message = "Máximo 50 caracteres")
        String numeroParte,

        @Size(max = 13, message = "Máximo 13 caracteres")
        String upc,

        @NotNull(message = "La garantía es obligatoria")
        @Min(value = 0, message = "La garantía no puede ser negativa")
        Integer garantiaMeses,

        @DecimalMin(value = "0.00", message = "El precio no puede ser negativo")
        @Digits(integer = 10, fraction = 2, message = "Formato de precio inválido")
        BigDecimal precioReferenciaUsd,

        @NotNull(message = "El stock mínimo es obligatorio")
        @Min(value = 0, message = "El stock mínimo no puede ser negativo")
        Integer stockMinimo,

        Boolean controlaSerie,

        Boolean activo,

        @Valid
        List<ValorCaracteristicaRequest> caracteristicas) {
}
