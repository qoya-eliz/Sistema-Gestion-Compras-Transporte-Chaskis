package pe.loschaskis.dto;

import java.math.BigDecimal;

// Pasajes e ingresos de una ruta
public class RutaIngresoDto {

    private final String ruta;
    private final Long pasajes;
    private final BigDecimal ingresos;

    public RutaIngresoDto(String ruta, Long pasajes, BigDecimal ingresos) {
        this.ruta = ruta;
        this.pasajes = pasajes;
        this.ingresos = ingresos;
    }

    public String getRuta() {
        return ruta;
    }

    public Long getPasajes() {
        return pasajes;
    }

    public BigDecimal getIngresos() {
        return ingresos;
    }
}
