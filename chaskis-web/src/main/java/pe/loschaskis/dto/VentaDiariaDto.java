package pe.loschaskis.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

// Ventas e ingresos de un día
public class VentaDiariaDto {

    private final LocalDate fecha;
    private final Long ventas;
    private final BigDecimal total;

    public VentaDiariaDto(LocalDate fecha, Long ventas, BigDecimal total) {
        this.fecha = fecha;
        this.ventas = ventas;
        this.total = total;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public Long getVentas() {
        return ventas;
    }

    public BigDecimal getTotal() {
        return total;
    }
}
