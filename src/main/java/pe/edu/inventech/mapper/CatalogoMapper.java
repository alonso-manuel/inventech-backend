package pe.edu.inventech.mapper;

import pe.edu.inventech.dto.CaracteristicaResponse;
import pe.edu.inventech.dto.CategoriaResponse;
import pe.edu.inventech.dto.MarcaResponse;
import pe.edu.inventech.dto.SubcategoriaResponse;
import pe.edu.inventech.model.Caracteristica;
import pe.edu.inventech.model.Categoria;
import pe.edu.inventech.model.Marca;
import pe.edu.inventech.model.Subcategoria;

import java.util.Comparator;
import java.util.List;

/** Convierte las entidades del catálogo a DTO. */
public final class CatalogoMapper {

    private CatalogoMapper() {
    }

    public static CategoriaResponse toResponse(Categoria c) {
        return new CategoriaResponse(c.getIdCategoria(), c.getNombre(), c.getActivo());
    }

    public static MarcaResponse toResponse(Marca m) {
        return new MarcaResponse(m.getIdMarca(), m.getNombre(), m.getActivo());
    }

    public static CaracteristicaResponse toResponse(Caracteristica c) {
        return new CaracteristicaResponse(c.getIdCaracteristica(), c.getNombre(), c.getEsFiltro());
    }

    /** Para listados: sin la plantilla de características. */
    public static SubcategoriaResponse toResumen(Subcategoria s) {
        return new SubcategoriaResponse(s.getIdSubcategoria(), s.getCategoria().getIdCategoria(),
                s.getCategoria().getNombre(), s.getNombre(), s.getActivo(), null);
    }

    /** Para el detalle: con la plantilla ordenada por nombre. */
    public static SubcategoriaResponse toDetalle(Subcategoria s) {
        List<CaracteristicaResponse> plantilla = s.getCaracteristicas().stream()
                .sorted(Comparator.comparing(Caracteristica::getNombre))
                .map(CatalogoMapper::toResponse)
                .toList();
        return new SubcategoriaResponse(s.getIdSubcategoria(), s.getCategoria().getIdCategoria(),
                s.getCategoria().getNombre(), s.getNombre(), s.getActivo(), plantilla);
    }
}
