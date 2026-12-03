package pe.loschaskis.dto;

import java.util.List;

// Etiquetas y valores de un gráfico
public class SerieGraficoDto {

    private final List<String> etiquetas;
    private final List<Number> valores;

    public SerieGraficoDto(List<String> etiquetas, List<Number> valores) {
        this.etiquetas = etiquetas;
        this.valores = valores;
    }

    public List<String> getEtiquetas() {
        return etiquetas;
    }

    public List<Number> getValores() {
        return valores;
    }
}
