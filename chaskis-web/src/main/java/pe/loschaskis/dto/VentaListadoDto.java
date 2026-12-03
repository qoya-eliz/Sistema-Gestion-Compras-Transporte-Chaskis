package pe.loschaskis.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import pe.loschaskis.modelo.enumeracion.MetodoPago;
import pe.loschaskis.modelo.enumeracion.TipoComprobante;

// Una fila del listado de ventas
public class VentaListadoDto {

    private final Long id;
    private final String codigo;
    private final LocalDateTime fecha;
    private final String comprador;
    private final String rutaCodigo;
    private final LocalDateTime salida;
    private final Integer pasajes;
    private final MetodoPago metodo;
    private final TipoComprobante tipoComprobante;
    private final String serie;
    private final Integer numero;
    private final BigDecimal total;

    public VentaListadoDto(Long id, String codigo, LocalDateTime fecha, String comprador, String rutaCodigo, LocalDateTime salida, Integer pasajes, MetodoPago metodo, TipoComprobante tipoComprobante, String serie, Integer numero, BigDecimal total) {
        this.id = id;
        this.codigo = codigo;
        this.fecha = fecha;
        this.comprador = comprador;
        this.rutaCodigo = rutaCodigo;
        this.salida = salida;
        this.pasajes = pasajes;
        this.metodo = metodo;
        this.tipoComprobante = tipoComprobante;
        this.serie = serie;
        this.numero = numero;
        this.total = total;
    }

    public Long getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public String getComprador() {
        return comprador;
    }

    public String getRutaCodigo() {
        return rutaCodigo;
    }

    public LocalDateTime getSalida() {
        return salida;
    }

    public Integer getPasajes() {
        return pasajes;
    }

    public MetodoPago getMetodo() {
        return metodo;
    }

    public TipoComprobante getTipoComprobante() {
        return tipoComprobante;
    }

    public String getSerie() {
        return serie;
    }

    public Integer getNumero() {
        return numero;
    }

    public BigDecimal getTotal() {
        return total;
    }

    // B001-000123
    public String getComprobante() {
        return serie == null ? "" : serie + "-" + String.format("%06d", numero);
    }
}
