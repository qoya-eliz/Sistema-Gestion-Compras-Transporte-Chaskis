package pe.loschaskis.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

// Pasajes vendidos en una fecha (procedimiento almacenado)
public class PasajesFechaDto {

    private final LocalDate fecha;
    private final Long pasajes;
    private final BigDecimal total;

    public PasajesFechaDto(LocalDate fecha, Long pasajes, BigDecimal total) {
        this.fecha = fecha;
        this.pasajes = pasajes;
        this.total = total;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public Long getPasajes() {
        return pasajes;
    }

    public BigDecimal getTotal() {
        return total;
    }
}
