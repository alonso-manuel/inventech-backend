package pe.edu.inventech.dto;

import java.math.BigDecimal;

public record ValorAlmacenResponse(Integer idAlmacen, String almacen, Long unidades, BigDecimal valorPen) {
}
