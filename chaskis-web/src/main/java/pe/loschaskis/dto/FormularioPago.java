package pe.loschaskis.dto;

import jakarta.validation.constraints.NotNull;
import pe.loschaskis.modelo.enumeracion.MetodoPago;
import pe.loschaskis.modelo.enumeracion.TipoComprobante;
import pe.loschaskis.modelo.enumeracion.TipoDocumento;

// Paso A5: comprobante, método de pago y términos
public class FormularioPago {

    @NotNull(message = "Elige el tipo de comprobante")
    private TipoComprobante tipoComprobante = TipoComprobante.BOLETA;

    // Boleta
    private TipoDocumento tipoDocumento = TipoDocumento.DNI;
    private String numeroDocumento;
    private String nombreCliente;

    // Factura
    private String ruc;
    private String razonSocial;
    private String direccionFiscal;

    @NotNull(message = "Elige un método de pago")
    private MetodoPago metodo;

    private boolean acepto;

    public TipoComprobante getTipoComprobante() {
        return tipoComprobante;
    }

    public void setTipoComprobante(TipoComprobante tipoComprobante) {
        this.tipoComprobante = tipoComprobante;
    }

    public TipoDocumento getTipoDocumento() {
        return tipoDocumento;
    }

    public void setTipoDocumento(TipoDocumento tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    public void setNumeroDocumento(String numeroDocumento) {
        this.numeroDocumento = numeroDocumento;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getRuc() {
        return ruc;
    }

    public void setRuc(String ruc) {
        this.ruc = ruc;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        this.razonSocial = razonSocial;
    }

    public String getDireccionFiscal() {
        return direccionFiscal;
    }

    public void setDireccionFiscal(String direccionFiscal) {
        this.direccionFiscal = direccionFiscal;
    }

    public MetodoPago getMetodo() {
        return metodo;
    }

    public void setMetodo(MetodoPago metodo) {
        this.metodo = metodo;
    }

    public boolean isAcepto() {
        return acepto;
    }

    public void setAcepto(boolean acepto) {
        this.acepto = acepto;
    }
}
