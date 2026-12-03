package pe.loschaskis.dto;

import java.util.List;

// Resultado de programar uno o varios viajes
public class ResultadoLoteDto {

    private final int creados;
    private final List<String> omitidos;

    public ResultadoLoteDto(int creados, List<String> omitidos) {
        this.creados = creados;
        this.omitidos = omitidos;
    }

    public int getCreados() {
        return creados;
    }

    public List<String> getOmitidos() {
        return omitidos;
    }
}
