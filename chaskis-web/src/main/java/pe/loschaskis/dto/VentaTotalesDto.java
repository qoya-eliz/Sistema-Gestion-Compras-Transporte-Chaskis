package pe.loschaskis.dto;

import java.math.BigDecimal;

// Totales de las ventas filtradas
public class VentaTotalesDto {

    private final Long cantidad;
    private final BigDecimal total;
    private final BigDecimal subtotal;
    private final BigDecimal igv;

    public VentaTotalesDto(Long cantidad, BigDecimal total, BigDecimal subtotal, BigDecimal igv) {
        // Sin ventas la suma llega nula: se muestra como cero
        this.cantidad = cantidad == null ? 0L : cantidad;
        this.total = total == null ? BigDecimal.ZERO : total;
        this.subtotal = subtotal == null ? BigDecimal.ZERO : subtotal;
        this.igv = igv == null ? BigDecimal.ZERO : igv;
    }

    public Long getCantidad() {
        return cantidad;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getIgv() {
        return igv;
    }
}
