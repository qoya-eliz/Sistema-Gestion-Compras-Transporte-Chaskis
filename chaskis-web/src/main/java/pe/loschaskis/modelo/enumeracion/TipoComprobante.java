package pe.loschaskis.modelo.enumeracion;

// Comprobantes de venta
public enum TipoComprobante {

    BOLETA("Boleta de venta"),
    FACTURA("Factura");

    // Texto que se muestra en pantalla
    private final String etiqueta;

    TipoComprobante(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
