package pe.loschaskis.dto;

import java.util.List;

// Un mes contra el anterior
public record ComparativoDto(MesResumenDto mesActual, MesResumenDto mesAnterior, Double variacionPorcentaje,
                             List<RutaComparativoDto> porRuta) {
}
