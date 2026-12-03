package pe.loschaskis.dto;

import java.math.BigDecimal;

// Indicadores de hoy para React
public record ResumenDto(BigDecimal ingresosHoy, long pasajesHoy, int salidasHoy, double ocupacionHoy) {
}
