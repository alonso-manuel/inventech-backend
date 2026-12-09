package pe.edu.inventech.service;

import org.springframework.http.HttpStatus;
import pe.edu.inventech.exception.ReglaNegocioException;

/** Convierte filtros de texto (ej. "venta") a enum; texto vacío = sin filtro. */
final class Enums {

    private Enums() {
    }

    static <E extends Enum<E>> E valor(Class<E> tipo, String texto, String campo) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return Enum.valueOf(tipo, texto.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new ReglaNegocioException(campo + " inválido: " + texto, HttpStatus.BAD_REQUEST);
        }
    }
}
