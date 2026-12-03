package pe.loschaskis.dto;

import java.math.BigDecimal;
import pe.loschaskis.modelo.enumeracion.MetodoPago;

// Ventas por medio de pago
public class MedioPagoDto {

    private final MetodoPago metodo;
    private final Long ventas;
    private final BigDecimal total;

    public MedioPagoDto(MetodoPago metodo, Long ventas, BigDecimal total) {
        this.metodo = metodo;
        this.ventas = ventas;
        this.total = total;
    }

    public MetodoPago getMetodo() {
        return metodo;
    }

    public Long getVentas() {
        return ventas;
    }

    public BigDecimal getTotal() {
        return total;
    }
}
