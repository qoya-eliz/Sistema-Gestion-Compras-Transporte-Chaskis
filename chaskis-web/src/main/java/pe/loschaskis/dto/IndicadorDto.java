package pe.loschaskis.dto;

import java.math.BigDecimal;

// Los 4 indicadores del dashboard
public class IndicadorDto {

    private final BigDecimal ingresosHoy;
    private final Double variacionIngresos;
    private final Long pasajesHoy;
    private final Long comprasHoy;
    private final int salidasHoy;
    private final int porSalir;
    private final int enRuta;
    private final int finalizadas;
    private final int ocupacionHoy;

    public IndicadorDto(BigDecimal ingresosHoy, Double variacionIngresos, Long pasajesHoy, Long comprasHoy, int salidasHoy, int porSalir, int enRuta, int finalizadas, int ocupacionHoy) {
        this.ingresosHoy = ingresosHoy;
        this.variacionIngresos = variacionIngresos;
        this.pasajesHoy = pasajesHoy;
        this.comprasHoy = comprasHoy;
        this.salidasHoy = salidasHoy;
        this.porSalir = porSalir;
        this.enRuta = enRuta;
        this.finalizadas = finalizadas;
        this.ocupacionHoy = ocupacionHoy;
    }

    public BigDecimal getIngresosHoy() {
        return ingresosHoy;
    }

    public Double getVariacionIngresos() {
        return variacionIngresos;
    }

    public Long getPasajesHoy() {
        return pasajesHoy;
    }

    public Long getComprasHoy() {
        return comprasHoy;
    }

    public int getSalidasHoy() {
        return salidasHoy;
    }

    public int getPorSalir() {
        return porSalir;
    }

    public int getEnRuta() {
        return enRuta;
    }

    public int getFinalizadas() {
        return finalizadas;
    }

    public int getOcupacionHoy() {
        return ocupacionHoy;
    }
}
