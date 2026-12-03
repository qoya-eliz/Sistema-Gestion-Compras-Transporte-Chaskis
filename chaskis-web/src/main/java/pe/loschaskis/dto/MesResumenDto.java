package pe.loschaskis.dto;

import java.math.BigDecimal;

// Totales de un mes
public record MesResumenDto(String mes, BigDecimal ingresos, long ventas, long pasajes) {
}
