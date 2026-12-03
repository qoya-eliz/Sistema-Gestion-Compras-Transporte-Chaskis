package pe.loschaskis.dto;

import java.math.BigDecimal;

// Ingresos de una ruta en el mes y en el anterior
public record RutaComparativoDto(String ruta, BigDecimal ingresosActual, BigDecimal ingresosAnterior, Double variacionPorcentaje) {
}
