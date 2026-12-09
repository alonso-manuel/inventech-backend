package pe.edu.inventech.dto;

import java.util.List;

/** En el listado "caracteristicas" viene en null; en el detalle trae la plantilla completa. */
public record SubcategoriaResponse(
        Integer idSubcategoria,
        Integer idCategoria,
        String categoria,
        String nombre,
        Boolean activo,
        List<CaracteristicaResponse> caracteristicas) {
}
