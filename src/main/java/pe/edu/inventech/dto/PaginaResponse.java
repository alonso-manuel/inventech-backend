package pe.edu.inventech.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/** Respuesta paginada simple y estable para el frontend (contenido + datos de la página). */
public record PaginaResponse<T>(
        List<T> contenido,
        int pagina,
        int tamanio,
        long totalElementos,
        int totalPaginas) {

    public static <T> PaginaResponse<T> de(Page<T> page) {
        return new PaginaResponse<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }
}
